package lk.ijse.drras.service.impl;
import lk.ijse.drras.service.user.ActingUser;
import lk.ijse.drras.service.geo.LocationPins;
import lk.ijse.drras.service.shelter.impl.ShelterServiceImpl;


import lk.ijse.drras.dto.shelter.ShelterDTO;
import lk.ijse.drras.dto.shelter.ShelterEventDTO;
import lk.ijse.drras.entity.geo.GeoLocation;
import lk.ijse.drras.entity.shelter.Shelter;
import lk.ijse.drras.entity.shelter.ShelterEvent;
import lk.ijse.drras.entity.user.User;
import lk.ijse.drras.enums.shelter.ShelterEventType;
import lk.ijse.drras.enums.shelter.ShelterStatus;
import lk.ijse.drras.exception.CustomException;
import lk.ijse.drras.exception.ResourceNotFoundException;
import lk.ijse.drras.repository.geo.GeoLocationRepository;
import lk.ijse.drras.repository.shelter.ShelterEventRepository;
import lk.ijse.drras.repository.shelter.ShelterRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.lang.reflect.Field;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ShelterServiceImplTest {

    @Mock private ShelterRepository shelterRepository;
    @Mock private GeoLocationRepository geoLocationRepository;
    @Mock private ShelterEventRepository shelterEventRepository;
    @Mock private ActingUser actingUser;

    private ShelterServiceImpl service;

    private final UUID shelterId = UUID.fromString("11111111-1111-1111-1111-111111111111");
    private final UUID locationId = UUID.fromString("22222222-2222-2222-2222-222222222222");
    private final UUID actorId = UUID.fromString("33333333-3333-3333-3333-333333333333");

    @BeforeEach
    void setUp() {
        service = new ShelterServiceImpl(
                shelterRepository, geoLocationRepository, shelterEventRepository, actingUser,
                org.mockito.Mockito.mock(LocationPins.class));
    }

    @Test
    void createIgnoresClientOccupancyAndStatus() {
        when(actingUser.require()).thenReturn(actor());
        when(geoLocationRepository.findById(locationId)).thenReturn(Optional.of(location()));
        when(shelterRepository.save(any())).thenAnswer(invocation -> {
            Shelter shelter = invocation.getArgument(0);
            shelter.setId(shelterId);
            return shelter;
        });

        ShelterDTO dto = shelterDto();
        dto.setCurrentOccupancy(40);
        dto.setStatus(ShelterStatus.CLOSED);
        ShelterDTO created = service.createShelter(dto);

        assertThat(created.getStatus()).isEqualTo(ShelterStatus.OPEN);
        assertThat(created.getCurrentOccupancy()).isZero();
        assertThat(created.getAvailableCapacity()).isEqualTo(20);
        ArgumentCaptor<ShelterEvent> event = ArgumentCaptor.forClass(ShelterEvent.class);
        verify(shelterEventRepository).save(event.capture());
        assertThat(event.getValue().getEventType()).isEqualTo(ShelterEventType.REGISTERED);
        assertThat(event.getValue().getActor().getId()).isEqualTo(actorId);
        assertThat(event.getValue().getMessage()).isEqualTo("Shelter registered.");
    }

    @Test
    void readShelterKeepsDistrictAndLeavesCoordinatesUnset() {
        Shelter shelter = openShelter();
        shelter.getLocation().setDistrict("Colombo");
        shelter.getLocation().setLatitude(6.9271);
        shelter.getLocation().setLongitude(79.8612);
        shelter.getLocation().setAddress("Temple lane");
        when(shelterRepository.findById(shelterId)).thenReturn(Optional.of(shelter));

        ShelterDTO dto = service.getShelterById(shelterId);

        assertThat(dto.getDistrict()).isEqualTo("Colombo");
        assertThat(dto.getLatitude()).isNull();
        assertThat(dto.getLongitude()).isNull();
        assertThat(dto.getAddress()).isNull();
        assertThat(dto.getContactNumber()).isEqualTo("0771234567");
    }

    @Test
    void capacityCannotDropBelowOccupancy() {
        when(actingUser.require()).thenReturn(actor());
        Shelter shelter = openShelter();
        shelter.setCurrentOccupancy(8);
        when(shelterRepository.findByIdForUpdate(shelterId)).thenReturn(Optional.of(shelter));

        ShelterDTO dto = shelterDto();
        dto.setCapacity(3);
        assertThatThrownBy(() -> service.updateShelter(shelterId, dto))
                .isInstanceOf(CustomException.class)
                .hasMessage("Shelter capacity cannot be below current occupancy");
    }

    @Test
    void closedShelterRejectsDetailChanges() {
        when(actingUser.require()).thenReturn(actor());
        Shelter shelter = openShelter();
        shelter.setStatus(ShelterStatus.CLOSED);
        when(shelterRepository.findByIdForUpdate(shelterId)).thenReturn(Optional.of(shelter));

        assertThatThrownBy(() -> service.updateShelter(shelterId, shelterDto()))
                .isInstanceOf(CustomException.class)
                .hasMessage("Shelter details cannot change while the shelter is CLOSED");
    }

    @Test
    void invalidStatusTransitionIsRejected() {
        when(actingUser.require()).thenReturn(actor());
        when(shelterRepository.findByIdForUpdate(shelterId)).thenReturn(Optional.of(openShelter()));

        assertThatThrownBy(() -> service.changeStatus(shelterId, ShelterStatus.OPEN))
                .isInstanceOf(CustomException.class)
                .hasMessage("Invalid shelter status transition from OPEN to OPEN");
    }

    @Test
    void missingShelterIsNotFound() {
        when(actingUser.require()).thenReturn(actor());
        when(shelterRepository.findByIdForUpdate(shelterId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.changeStatus(shelterId, ShelterStatus.CLOSED))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Shelter not found");
    }

    @Test
    void historyBlocksDelete() {
        Shelter shelter = openShelter();
        when(shelterRepository.findById(shelterId)).thenReturn(Optional.of(shelter));
        when(shelterEventRepository.existsByShelter_Id(shelterId)).thenReturn(true);

        assertThatThrownBy(() -> service.deleteShelter(shelterId))
                .isInstanceOf(CustomException.class)
                .hasMessage("Shelter history cannot be deleted");
    }

    @Test
    void publicShelterEventDoesNotExposeTheActor() {
        assertThat(ShelterEventDTO.class.getDeclaredFields())
                .extracting(Field::getName)
                .doesNotContain("actor", "actorId", "email", "phone", "username");
    }

    private ShelterDTO shelterDto() {
        ShelterDTO dto = new ShelterDTO();
        dto.setName("Temple hall");
        dto.setCapacity(20);
        dto.setContactNumber("0771234567");
        dto.setLocationId(locationId.toString());
        dto.setFacilities("Water");
        return dto;
    }

    private Shelter openShelter() {
        Shelter shelter = new Shelter();
        shelter.setId(shelterId);
        shelter.setName("Temple hall");
        shelter.setCapacity(20);
        shelter.setCurrentOccupancy(0);
        shelter.setContactNumber("0771234567");
        shelter.setStatus(ShelterStatus.OPEN);
        shelter.setLocation(location());
        return shelter;
    }

    private GeoLocation location() {
        GeoLocation location = new GeoLocation();
        location.setId(locationId);
        return location;
    }

    private User actor() {
        User user = new User();
        user.setId(actorId);
        user.setEmail("officer@drras.test");
        return user;
    }
}
