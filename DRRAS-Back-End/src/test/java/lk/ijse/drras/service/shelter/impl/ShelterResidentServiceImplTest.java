package lk.ijse.drras.service.shelter.impl;
import lk.ijse.drras.service.shelter.impl.ShelterResidentServiceImpl;
import lk.ijse.drras.service.user.ActingUser;
import jakarta.persistence.EntityManager;
import lk.ijse.drras.dto.shelter.ShelterResidentDTO;
import lk.ijse.drras.entity.shelter.Shelter;
import lk.ijse.drras.entity.shelter.ShelterResident;
import lk.ijse.drras.entity.shelter.ShelterResidentEvent;
import lk.ijse.drras.entity.user.User;
import lk.ijse.drras.entity.victim.VictimRequest;
import lk.ijse.drras.enums.victim.RequestStatus;
import lk.ijse.drras.enums.shelter.ShelterResidentEventType;
import lk.ijse.drras.enums.shelter.ShelterResidentStatus;
import lk.ijse.drras.enums.shelter.ShelterStatus;
import lk.ijse.drras.exception.ConflictException;
import lk.ijse.drras.exception.CustomException;
import lk.ijse.drras.exception.ResourceNotFoundException;
import lk.ijse.drras.repository.shelter.ShelterRepository;
import lk.ijse.drras.repository.shelter.ShelterResidentEventRepository;
import lk.ijse.drras.repository.shelter.ShelterResidentRepository;
import lk.ijse.drras.repository.shelter.StayLocation;
import lk.ijse.drras.repository.victim.VictimRequestRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ShelterResidentServiceImplTest {

    @Mock private ShelterResidentRepository shelterResidentRepository;
    @Mock private ShelterRepository shelterRepository;
    @Mock private VictimRequestRepository victimRequestRepository;
    @Mock private ShelterResidentEventRepository shelterResidentEventRepository;
    @Mock private ActingUser actingUser;
    @Mock private EntityManager entityManager;

    private ShelterResidentServiceImpl service;

    private final UUID shelterId = UUID.fromString("aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa");
    private final UUID otherShelterId = UUID.fromString("00000000-0000-0000-0000-000000000001");
    private final UUID requestId = UUID.fromString("bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb");
    private final UUID stayId = UUID.fromString("cccccccc-cccc-cccc-cccc-cccccccccccc");
    private final UUID actorId = UUID.fromString("dddddddd-dddd-dddd-dddd-dddddddddddd");

    @BeforeEach
    void setUp() {
        service = new ShelterResidentServiceImpl(
                shelterResidentRepository,
                shelterRepository,
                victimRequestRepository,
                shelterResidentEventRepository,
                actingUser,
                entityManager
        );
    }

    @Test
    void checkInUsesTheRequestHeadcountAndDoesNotChangeRequestStatus() {
        Shelter shelter = shelter(shelterId, ShelterStatus.OPEN, 10, 0);
        VictimRequest request = request(RequestStatus.PENDING, 4);
        when(actingUser.require()).thenReturn(actor());
        when(shelterRepository.findByIdForUpdate(shelterId)).thenReturn(Optional.of(shelter));
        when(victimRequestRepository.findByIdForUpdate(requestId)).thenReturn(Optional.of(request));
        when(shelterResidentRepository.lockCheckedInIds(requestId)).thenReturn(List.of());
        when(shelterResidentRepository.save(any())).thenAnswer(invocation -> {
            ShelterResident stay = invocation.getArgument(0);
            stay.setId(stayId);
            return stay;
        });

        ShelterResidentDTO dto = new ShelterResidentDTO();
        dto.setShelterId(shelterId.toString());
        dto.setVictimRequestId(requestId.toString());
        ShelterResidentDTO created = service.createShelterResident(dto);

        assertThat(created.getPeopleCount()).isEqualTo(4);
        assertThat(created.getName()).isEqualTo("Nimal Perera");
        assertThat(created.getStatus()).isEqualTo(ShelterResidentStatus.CHECKED_IN);
        assertThat(shelter.getCurrentOccupancy()).isEqualTo(4);
        assertThat(request.getStatus()).isEqualTo(RequestStatus.PENDING);
        InOrder order = inOrder(shelterRepository, victimRequestRepository);
        order.verify(shelterRepository).findByIdForUpdate(shelterId);
        order.verify(victimRequestRepository).findByIdForUpdate(requestId);
        ArgumentCaptor<ShelterResidentEvent> event = ArgumentCaptor.forClass(ShelterResidentEvent.class);
        verify(shelterResidentEventRepository).save(event.capture());
        assertThat(event.getValue().getActor().getId()).isEqualTo(actorId);
        assertThat(event.getValue().getMessage()).isEqualTo("Checked in 4 people.");
    }

    @Test
    void duplicateActiveStayIsRejected() {
        Shelter shelter = shelter(shelterId, ShelterStatus.OPEN, 10, 1);
        when(actingUser.require()).thenReturn(actor());
        when(shelterRepository.findByIdForUpdate(shelterId)).thenReturn(Optional.of(shelter));
        when(victimRequestRepository.findByIdForUpdate(requestId)).thenReturn(Optional.of(request(RequestStatus.PENDING, 2)));
        when(shelterResidentRepository.lockCheckedInIds(requestId)).thenReturn(List.of(new byte[16]));

        assertThatThrownBy(() -> service.createShelterResident(requestStay()))
                .isInstanceOf(CustomException.class)
                .hasMessage("Victim request already has an active shelter stay");
        assertThat(shelter.getCurrentOccupancy()).isEqualTo(1);
    }

    @Test
    void closedRequestAndClosedShelterAreRejected() {
        Shelter closed = shelter(shelterId, ShelterStatus.CLOSED, 10, 0);
        when(actingUser.require()).thenReturn(actor());
        when(shelterRepository.findByIdForUpdate(shelterId)).thenReturn(Optional.of(closed));
        assertThatThrownBy(() -> service.createShelterResident(requestStay()))
                .isInstanceOf(CustomException.class)
                .hasMessage("Shelter is not open for check-in");

        Shelter open = shelter(shelterId, ShelterStatus.OPEN, 10, 0);
        when(shelterRepository.findByIdForUpdate(shelterId)).thenReturn(Optional.of(open));
        when(victimRequestRepository.findByIdForUpdate(requestId))
                .thenReturn(Optional.of(request(RequestStatus.CANCELLED, 2)));
        assertThatThrownBy(() -> service.createShelterResident(requestStay()))
                .isInstanceOf(CustomException.class)
                .hasMessage("Shelter can only be assigned to an open victim request");
        assertThat(open.getCurrentOccupancy()).isZero();
    }

    @Test
    void walkInRequiresAName() {
        Shelter shelter = shelter(shelterId, ShelterStatus.OPEN, 5, 0);
        when(actingUser.require()).thenReturn(actor());
        when(shelterRepository.findByIdForUpdate(shelterId)).thenReturn(Optional.of(shelter));
        ShelterResidentDTO dto = new ShelterResidentDTO();
        dto.setShelterId(shelterId.toString());

        assertThatThrownBy(() -> service.createShelterResident(dto))
                .isInstanceOf(CustomException.class)
                .hasMessage("Resident name is required");
        assertThat(shelter.getCurrentOccupancy()).isZero();
    }

    @Test
    void checkOutLocksParentsBeforeTheStayAndReleasesOccupancy() {
        Shelter shelter = shelter(shelterId, ShelterStatus.OPEN, 10, 4);
        ShelterResident stay = stay(shelter, request(RequestStatus.IN_PROGRESS, 4), 4);
        when(shelterResidentRepository.findStayLocationById(stayId))
                .thenReturn(Optional.of(new StayLocation(shelterId, requestId)));
        when(actingUser.require()).thenReturn(actor());
        when(shelterRepository.findByIdForUpdate(shelterId)).thenReturn(Optional.of(shelter));
        when(victimRequestRepository.findByIdForUpdate(requestId)).thenReturn(Optional.of(stay.getVictimRequest()));
        when(shelterResidentRepository.findByIdForUpdate(stayId)).thenReturn(Optional.of(stay));

        ShelterResidentDTO checkedOut = service.checkOut(stayId);

        assertThat(checkedOut.getStatus()).isEqualTo(ShelterResidentStatus.CHECKED_OUT);
        assertThat(shelter.getCurrentOccupancy()).isEqualTo(0);
        InOrder order = inOrder(shelterResidentRepository, entityManager, actingUser, shelterRepository, victimRequestRepository);
        order.verify(shelterResidentRepository).findStayLocationById(stayId);
        order.verify(entityManager).clear();
        order.verify(actingUser).require();
        order.verify(shelterRepository).findByIdForUpdate(shelterId);
        order.verify(victimRequestRepository).findByIdForUpdate(requestId);
        order.verify(shelterResidentRepository).findByIdForUpdate(stayId);
    }

    @Test
    void staleShelterOnCheckOutDoesNotDecrementOccupancy() {
        Shelter stale = shelter(shelterId, ShelterStatus.OPEN, 10, 4);
        Shelter current = shelter(otherShelterId, ShelterStatus.OPEN, 10, 2);
        ShelterResident stay = stay(current, request(RequestStatus.PENDING, 2), 2);
        when(shelterResidentRepository.findStayLocationById(stayId))
                .thenReturn(Optional.of(new StayLocation(shelterId, requestId)));
        when(actingUser.require()).thenReturn(actor());
        when(shelterRepository.findByIdForUpdate(shelterId)).thenReturn(Optional.of(stale));
        when(victimRequestRepository.findByIdForUpdate(requestId)).thenReturn(Optional.of(stay.getVictimRequest()));
        when(shelterResidentRepository.findByIdForUpdate(stayId)).thenReturn(Optional.of(stay));

        assertThatThrownBy(() -> service.checkOut(stayId))
                .isInstanceOf(ConflictException.class)
                .hasMessage(ShelterResidentServiceImpl.STALE_STAY);
        assertThat(stale.getCurrentOccupancy()).isEqualTo(4);
        assertThat(current.getCurrentOccupancy()).isEqualTo(2);
        verify(shelterRepository, never()).save(any());
    }

    @Test
    void transferLocksSheltersInIdOrderAndMovesOccupancyOnce() {
        Shelter source = shelter(shelterId, ShelterStatus.OPEN, 10, 3);
        Shelter destination = shelter(otherShelterId, ShelterStatus.OPEN, 10, 1);
        ShelterResident stay = stay(source, request(RequestStatus.PENDING, 2), 2);
        when(shelterResidentRepository.findStayLocationById(stayId))
                .thenReturn(Optional.of(new StayLocation(shelterId, requestId)));
        when(actingUser.require()).thenReturn(actor());
        when(shelterRepository.findByIdForUpdate(otherShelterId)).thenReturn(Optional.of(destination));
        when(shelterRepository.findByIdForUpdate(shelterId)).thenReturn(Optional.of(source));
        when(victimRequestRepository.findByIdForUpdate(requestId)).thenReturn(Optional.of(stay.getVictimRequest()));
        when(shelterResidentRepository.findByIdForUpdate(stayId)).thenReturn(Optional.of(stay));
        when(shelterResidentRepository.save(any())).thenAnswer(invocation -> {
            ShelterResident saved = invocation.getArgument(0);
            if (saved.getId() == null) {
                saved.setId(UUID.fromString("eeeeeeee-eeee-eeee-eeee-eeeeeeeeeeee"));
            }
            return saved;
        });

        ShelterResidentDTO moved = service.transfer(stayId, otherShelterId);

        assertThat(source.getCurrentOccupancy()).isEqualTo(1);
        assertThat(destination.getCurrentOccupancy()).isEqualTo(3);
        assertThat(stay.getStatus()).isEqualTo(ShelterResidentStatus.TRANSFERRED);
        assertThat(moved.getStatus()).isEqualTo(ShelterResidentStatus.CHECKED_IN);
        assertThat(moved.getShelterId()).isEqualTo(otherShelterId.toString());
        assertThat(moved.getVictimRequestId()).isEqualTo(requestId.toString());
        List<UUID> lockOrder = new ArrayList<>(List.of(shelterId, otherShelterId));
        lockOrder.sort(UUID::compareTo);
        InOrder order = inOrder(shelterRepository);
        order.verify(shelterRepository).findByIdForUpdate(lockOrder.get(0));
        order.verify(shelterRepository).findByIdForUpdate(lockOrder.get(1));
        ArgumentCaptor<ShelterResidentEvent> events = ArgumentCaptor.forClass(ShelterResidentEvent.class);
        verify(shelterResidentEventRepository, org.mockito.Mockito.times(2)).save(events.capture());
        assertThat(events.getAllValues()).allSatisfy(event -> assertThat(event.getActor().getId()).isEqualTo(actorId));
        assertThat(events.getAllValues()).extracting(ShelterResidentEvent::getEventType)
                .containsExactly(ShelterResidentEventType.TRANSFERRED, ShelterResidentEventType.CHECKED_IN);
    }

    @Test
    void staleTransferDoesNotChangeEitherShelter() {
        Shelter source = shelter(shelterId, ShelterStatus.OPEN, 10, 2);
        Shelter destination = shelter(otherShelterId, ShelterStatus.OPEN, 10, 0);
        Shelter actual = shelter(UUID.fromString("ffffffff-ffff-ffff-ffff-ffffffffffff"), ShelterStatus.OPEN, 10, 2);
        ShelterResident stay = stay(actual, request(RequestStatus.PENDING, 2), 2);
        when(shelterResidentRepository.findStayLocationById(stayId))
                .thenReturn(Optional.of(new StayLocation(shelterId, requestId)));
        when(actingUser.require()).thenReturn(actor());
        when(shelterRepository.findByIdForUpdate(otherShelterId)).thenReturn(Optional.of(destination));
        when(shelterRepository.findByIdForUpdate(shelterId)).thenReturn(Optional.of(source));
        when(victimRequestRepository.findByIdForUpdate(requestId)).thenReturn(Optional.of(stay.getVictimRequest()));
        when(shelterResidentRepository.findByIdForUpdate(stayId)).thenReturn(Optional.of(stay));

        assertThatThrownBy(() -> service.transfer(stayId, otherShelterId))
                .isInstanceOf(ConflictException.class)
                .hasMessage(ShelterResidentServiceImpl.STALE_STAY);
        assertThat(source.getCurrentOccupancy()).isEqualTo(2);
        assertThat(destination.getCurrentOccupancy()).isZero();
        verify(shelterRepository, never()).save(any());
    }

    @Test
    void sameShelterTransferIsRejectedBeforeLocks() {
        when(shelterResidentRepository.findStayLocationById(stayId))
                .thenReturn(Optional.of(new StayLocation(shelterId, null)));

        assertThatThrownBy(() -> service.transfer(stayId, shelterId))
                .isInstanceOf(CustomException.class)
                .hasMessage("Transfer to the same shelter is not allowed");
        verify(entityManager, never()).clear();
        verify(shelterRepository, never()).findByIdForUpdate(any());
    }

    @Test
    void missingShelterIsNotFound() {
        when(actingUser.require()).thenReturn(actor());
        when(shelterRepository.findByIdForUpdate(shelterId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.createShelterResident(requestStay()))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Shelter not found");
    }

    @Test
    void historyBlocksStayDeletion() {
        when(shelterResidentRepository.findById(stayId)).thenReturn(Optional.of(new ShelterResident()));
        when(shelterResidentEventRepository.existsByShelterResident_Id(stayId)).thenReturn(true);

        assertThatThrownBy(() -> service.deleteShelterResident(stayId))
                .isInstanceOf(CustomException.class)
                .hasMessage("Shelter stay history cannot be deleted");
    }

    private ShelterResidentDTO requestStay() {
        ShelterResidentDTO dto = new ShelterResidentDTO();
        dto.setShelterId(shelterId.toString());
        dto.setVictimRequestId(requestId.toString());
        return dto;
    }

    private Shelter shelter(UUID id, ShelterStatus status, int capacity, int occupancy) {
        Shelter shelter = new Shelter();
        shelter.setId(id);
        shelter.setStatus(status);
        shelter.setCapacity(capacity);
        shelter.setCurrentOccupancy(occupancy);
        shelter.setName("Hall");
        return shelter;
    }

    private VictimRequest request(RequestStatus status, int people) {
        VictimRequest request = new VictimRequest();
        request.setId(requestId);
        request.setStatus(status);
        request.setNumberOfPeople(people);
        request.setContactName("Nimal Perera");
        return request;
    }

    private ShelterResident stay(Shelter shelter, VictimRequest request, int people) {
        ShelterResident stay = new ShelterResident();
        stay.setId(stayId);
        stay.setShelter(shelter);
        stay.setVictimRequest(request);
        stay.setPeopleCount(people);
        stay.setStatus(ShelterResidentStatus.CHECKED_IN);
        stay.setName(request.getContactName());
        return stay;
    }

    private User actor() {
        User user = new User();
        user.setId(actorId);
        user.setEmail("officer@drras.test");
        return user;
    }
}
