package lk.ijse.drras.service.impl;
import lk.ijse.drras.service.user.ActingUser;
import lk.ijse.drras.service.disaster.impl.SeverityScoringServiceImpl;
import lk.ijse.drras.service.victim.VictimRequestServiceImpl;


import jakarta.persistence.EntityManager;
import lk.ijse.drras.dto.victim.VictimRequestDTO;
import lk.ijse.drras.dto.victim.EmergencyRegistrationDTO;
import lk.ijse.drras.entity.disaster.DisasterEvent;
import lk.ijse.drras.entity.disaster.DisasterEventHistory;
import lk.ijse.drras.entity.geo.GeoLocation;
import lk.ijse.drras.entity.user.User;
import lk.ijse.drras.entity.victim.VictimRequest;
import lk.ijse.drras.enums.victim.AssistanceType;
import lk.ijse.drras.entity.victim.VictimRequestEvent;
import lk.ijse.drras.enums.geo.LocationAccuracy;
import lk.ijse.drras.enums.geo.LocationChangeKind;
import lk.ijse.drras.enums.geo.LocationSource;
import lk.ijse.drras.enums.disaster.DisasterEventType;
import lk.ijse.drras.enums.disaster.DisasterStatus;
import lk.ijse.drras.enums.disaster.EmergencyType;
import lk.ijse.drras.enums.victim.PriorityLevel;
import lk.ijse.drras.enums.victim.RequestStatus;
import lk.ijse.drras.enums.inventory.ReservationStatus;
import lk.ijse.drras.enums.victim.VictimCondition;
import lk.ijse.drras.exception.CustomException;
import lk.ijse.drras.repository.disaster.DisasterEventHistoryRepository;
import lk.ijse.drras.repository.disaster.DisasterEventRepository;
import lk.ijse.drras.repository.geo.GeoLocationRepository;
import lk.ijse.drras.repository.rescue.RescueMissionRepository;
import lk.ijse.drras.repository.inventory.ResourceReservationRepository;
import lk.ijse.drras.repository.victim.VictimRequestEventRepository;
import lk.ijse.drras.repository.victim.VictimRequestRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class VictimRequestServiceImplTest {

    @Mock private VictimRequestRepository victimRequestRepository;
    @Mock private DisasterEventRepository disasterEventRepository;
    @Mock private GeoLocationRepository geoLocationRepository;
    @Mock private ResourceReservationRepository resourceReservationRepository;
    @Mock private RescueMissionRepository rescueMissionRepository;
    @Mock private VictimRequestEventRepository victimRequestEventRepository;
    @Mock private DisasterEventHistoryRepository disasterEventHistoryRepository;
    @Mock private ActingUser actingUser;
    @Mock private EntityManager entityManager;

    private VictimRequestServiceImpl service;

    private final UUID eventId = UUID.fromString("aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaa1");
    private final UUID locationId = UUID.fromString("bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbb1");
    private final UUID requestId = UUID.fromString("cccccccc-cccc-cccc-cccc-ccccccccccc1");

    @BeforeEach
    void setUp() {
        ModelMapper modelMapper = new ModelMapper();
        modelMapper.getConfiguration().setPropertyCondition(
                context -> !UUID.class.equals(context.getDestinationType()));
        service = new VictimRequestServiceImpl(
                victimRequestRepository,
                disasterEventRepository,
                geoLocationRepository,
                new SeverityScoringServiceImpl(),
                modelMapper,
                resourceReservationRepository,
                rescueMissionRepository,
                victimRequestEventRepository,
                disasterEventHistoryRepository,
                actingUser,
                entityManager
        );
    }

    @Test
    void createIgnoresClientScorePriorityAndStatus() {
        stubReferences();
        when(victimRequestRepository.save(any())).thenAnswer(invocation -> {
            VictimRequest request = invocation.getArgument(0);
            if (request.getId() == null) {
                request.setId(UUID.randomUUID());
            }
            return request;
        });

        VictimRequestDTO dto = requestDto();
        dto.setSeverityScore(99.0);
        dto.setPriorityLevel(PriorityLevel.CRITICAL);
        dto.setStatus(RequestStatus.COMPLETED);

        VictimRequestDTO created = service.createVictimRequest(dto);

        assertThat(created.getStatus()).isEqualTo(RequestStatus.PENDING);
        assertThat(created.getSeverityScore()).isEqualTo(30.0);
        assertThat(created.getPriorityLevel()).isEqualTo(PriorityLevel.LOW);

        ArgumentCaptor<VictimRequest> saved = ArgumentCaptor.forClass(VictimRequest.class);
        verify(victimRequestRepository).save(saved.capture());
        assertThat(saved.getValue().getStatus()).isEqualTo(RequestStatus.PENDING);
        assertThat(saved.getValue().getPriorityLevel()).isEqualTo(PriorityLevel.LOW);
        assertThat(saved.getValue().getSeverityScore()).isEqualTo(30.0);
    }

    @Test
    void createRejectsMissingOrNonPositiveHeadcount() {
        VictimRequestDTO missing = requestDto();
        missing.setNumberOfPeople(null);
        assertThatThrownBy(() -> service.createVictimRequest(missing))
                .isInstanceOf(CustomException.class)
                .hasMessage("Emergency type, victim condition, and number of people are required");

        VictimRequestDTO zero = requestDto();
        zero.setNumberOfPeople(0);
        assertThatThrownBy(() -> service.createVictimRequest(zero))
                .isInstanceOf(CustomException.class)
                .hasMessage("Number of people must be positive");

        verify(victimRequestRepository, never()).save(any());
    }

    @Test
    void createRejectsADisasterThatIsNotActive() {
        DisasterEvent event = new DisasterEvent();
        event.setId(eventId);
        event.setStatus(DisasterStatus.RESOLVED);
        when(disasterEventRepository.findByIdForUpdate(eventId)).thenReturn(Optional.of(event));

        assertThatThrownBy(() -> service.createVictimRequest(requestDto()))
                .isInstanceOf(CustomException.class)
                .hasMessage("Victim requests can only be registered for an active disaster");

        verify(victimRequestRepository, never()).save(any());
    }

    @Test
    void publicRegistrationOpensAnUnverifiedDisasterWhenNoneIsOnFile() {
        UUID openedId = UUID.fromString("ffffffff-ffff-ffff-ffff-ffffffffffff");
        when(disasterEventRepository.save(any(DisasterEvent.class))).thenAnswer(invocation -> {
            DisasterEvent event = invocation.getArgument(0);
            event.setId(openedId);
            return event;
        });
        when(geoLocationRepository.save(any(GeoLocation.class))).thenAnswer(invocation -> {
            GeoLocation location = invocation.getArgument(0);
            location.setId(UUID.randomUUID());
            return location;
        });
        when(victimRequestRepository.save(any())).thenAnswer(invocation -> {
            VictimRequest request = invocation.getArgument(0);
            request.setId(requestId);
            return request;
        });

        VictimRequestDTO dto = requestDto();
        dto.setDisasterEventId(null);
        dto.setRegisterNewDisaster(true);

        VictimRequestDTO created = service.createVictimRequest(dto);

        ArgumentCaptor<DisasterEvent> opened = ArgumentCaptor.forClass(DisasterEvent.class);
        verify(disasterEventRepository).save(opened.capture());
        assertThat(opened.getValue().getStatus()).isEqualTo(DisasterStatus.UNVERIFIED);
        assertThat(opened.getValue().getDisasterType()).isEqualTo(EmergencyType.OTHER);
        assertThat(opened.getValue().getDescription()).isEqualTo("One person needs assistance");
        assertThat(opened.getValue().getLocation().getLatitude()).isEqualTo(6.91);
        ArgumentCaptor<DisasterEventHistory> history = ArgumentCaptor.forClass(DisasterEventHistory.class);
        verify(disasterEventHistoryRepository).save(history.capture());
        assertThat(history.getValue().getEventType()).isEqualTo(DisasterEventType.REGISTERED);
        assertThat(history.getValue().getActor()).isNull();
        assertThat(created.getDisasterEventId()).isEqualTo(openedId.toString());
        assertThat(created.getLocationId()).isNotEqualTo(opened.getValue().getLocation().getId().toString());
        verify(disasterEventRepository, never()).findByIdForUpdate(any());
    }

    @Test
    void unregisteredDisasterRequiresAMapLocation() {
        VictimRequestDTO dto = requestDto();
        dto.setDisasterEventId(null);
        dto.setRegisterNewDisaster(true);
        dto.setLatitude(null);
        dto.setLongitude(null);

        assertThatThrownBy(() -> service.createVictimRequest(dto))
                .isInstanceOf(CustomException.class)
                .hasMessage("A map location is required when the disaster is not registered yet");
        verify(disasterEventRepository, never()).save(any());
    }

    @Test
    void registrationRejectsBothARegisteredDisasterAndANewReport() {
        VictimRequestDTO dto = requestDto();
        dto.setRegisterNewDisaster(true);

        assertThatThrownBy(() -> service.createVictimRequest(dto))
                .isInstanceOf(CustomException.class)
                .hasMessage("Choose a registered disaster or report one that is not registered yet");
    }

    @Test
    void publicRegistrationAcceptsAnUnverifiedDisasterThatIsAlreadyOnFile() {
        DisasterEvent event = new DisasterEvent();
        event.setId(eventId);
        event.setStatus(DisasterStatus.UNVERIFIED);
        when(disasterEventRepository.findByIdForUpdate(eventId)).thenReturn(Optional.of(event));
        when(geoLocationRepository.save(any(GeoLocation.class))).thenAnswer(invocation -> {
            GeoLocation location = invocation.getArgument(0);
            location.setId(UUID.randomUUID());
            return location;
        });
        when(victimRequestRepository.save(any())).thenAnswer(invocation -> {
            VictimRequest request = invocation.getArgument(0);
            request.setId(requestId);
            return request;
        });

        VictimRequestDTO created = service.createVictimRequest(requestDto());

        assertThat(created.getDisasterEventId()).isEqualTo(eventId.toString());
        verify(disasterEventRepository, never()).save(any());
    }

    @Test
    void publicRegistrationRejectsAnExistingLocationId() {
        DisasterEvent event = new DisasterEvent();
        event.setId(eventId);
        event.setStatus(DisasterStatus.ACTIVE);
        when(disasterEventRepository.findByIdForUpdate(eventId)).thenReturn(Optional.of(event));

        VictimRequestDTO dto = requestDto();
        dto.setLocationId(locationId.toString());

        assertThatThrownBy(() -> service.createVictimRequest(dto))
                .isInstanceOf(CustomException.class)
                .hasMessage("Public registration cannot use an existing location");
        verify(victimRequestRepository, never()).save(any());
    }

    @Test
    void publicRegistrationRecordsANullActorAndTheCaptureSource() {
        stubReferences();
        when(victimRequestRepository.save(any())).thenAnswer(invocation -> {
            VictimRequest request = invocation.getArgument(0);
            request.setId(requestId);
            return request;
        });

        VictimRequestDTO created = service.createVictimRequest(requestDto());

        assertThat(created.getCaptureSource()).isEqualTo(LocationSource.DEVICE_GPS);
        assertThat(created.getLatitude()).isEqualTo(6.91);
        assertThat(created.getLongitude()).isEqualTo(79.85);
        ArgumentCaptor<VictimRequestEvent> event = ArgumentCaptor.forClass(VictimRequestEvent.class);
        verify(victimRequestEventRepository).save(event.capture());
        assertThat(event.getValue().getActor()).isNull();
        assertThat(event.getValue().getChangeKind()).isEqualTo(LocationChangeKind.INITIAL_CAPTURE);
        assertThat(event.getValue().getNewLatitude()).isEqualTo(6.91);
        assertThat(event.getValue().getNewLongitude()).isEqualTo(79.85);
        assertThat(event.getValue().getCaptureSource()).isEqualTo(LocationSource.DEVICE_GPS);
    }

    @Test
    void publicRegistrationRejectsAnOutOfRangeCoordinate() {
        DisasterEvent event = new DisasterEvent();
        event.setId(eventId);
        event.setStatus(DisasterStatus.ACTIVE);
        when(disasterEventRepository.findByIdForUpdate(eventId)).thenReturn(Optional.of(event));
        VictimRequestDTO dto = requestDto();
        dto.setLatitude(90.1);

        assertThatThrownBy(() -> service.createVictimRequest(dto))
                .isInstanceOf(CustomException.class)
                .hasMessage("Latitude must be between -90 and 90 and longitude between -180 and 180");
        verify(victimRequestRepository, never()).save(any());
    }

    @Test
    void emergencyRegistrationRejectsTheDisasterLocation() {
        GeoLocation shared = locatedPin(locationId, 6.9, 79.8);
        DisasterEvent event = new DisasterEvent();
        event.setId(eventId);
        event.setStatus(DisasterStatus.ACTIVE);
        event.setLocation(shared);
        when(disasterEventRepository.findByIdForUpdate(eventId)).thenReturn(Optional.of(event));
        when(actingUser.require()).thenReturn(actor());
        when(geoLocationRepository.findById(locationId)).thenReturn(Optional.of(shared));

        EmergencyRegistrationDTO dto = new EmergencyRegistrationDTO();
        dto.setDisasterEventId(eventId.toString());
        dto.setLocationId(locationId.toString());
        dto.setLocationAccuracy(LocationAccuracy.EXACT);
        dto.setLocationSource(LocationSource.DEVICE_GPS);
        dto.setEmergencyType(EmergencyType.FLOOD);
        dto.setAssistanceType(AssistanceType.RESCUE);
        dto.setDescription("Uses the disaster pin");
        dto.setNumberOfPeople(1);
        dto.setCondition(VictimCondition.STABLE);

        assertThatThrownBy(() -> service.registerEmergency(dto))
                .isInstanceOf(CustomException.class)
                .hasMessage("Victim location must not reuse the disaster location");
        verify(victimRequestRepository, never()).save(any());
    }

    @Test
    void emergencyRegistrationAllowsMissingIdentityAndOmitsTheDisasterPin() {
        DisasterEvent event = new DisasterEvent();
        event.setId(eventId);
        event.setStatus(DisasterStatus.ACTIVE);
        when(disasterEventRepository.findByIdForUpdate(eventId)).thenReturn(Optional.of(event));
        when(actingUser.require()).thenReturn(actor());
        when(victimRequestRepository.save(any())).thenAnswer(invocation -> {
            VictimRequest request = invocation.getArgument(0);
            request.setId(requestId);
            return request;
        });

        EmergencyRegistrationDTO dto = new EmergencyRegistrationDTO();
        dto.setDisasterEventId(eventId.toString());
        dto.setLocationAccuracy(LocationAccuracy.DISASTER_AREA);
        dto.setEmergencyType(EmergencyType.FLOOD);
        dto.setAssistanceType(AssistanceType.BASIC_NEEDS);
        dto.setDescription("Names not yet taken");
        dto.setNumberOfPeople(4);
        dto.setCondition(VictimCondition.INJURED);

        VictimRequestDTO created = service.registerEmergency(dto);

        assertThat(created.getId()).isEqualTo(requestId.toString());
        assertThat(created.getStatus()).isEqualTo(RequestStatus.PENDING);
        assertThat(created.getContactName()).isNull();
        assertThat(created.getContactNumber()).isNull();
        assertThat(created.getLocationId()).isNull();
        assertThat(created.getLocationAccuracy()).isEqualTo(LocationAccuracy.DISASTER_AREA);
        assertThat(created.getCaptureSource()).isNull();
        verify(geoLocationRepository, never()).findById(any());
        ArgumentCaptor<VictimRequestEvent> recorded = ArgumentCaptor.forClass(VictimRequestEvent.class);
        verify(victimRequestEventRepository).save(recorded.capture());
        assertThat(recorded.getValue().getActor().getId()).isEqualTo(actor().getId());
        assertThat(recorded.getValue().getChangeKind()).isNull();
    }

    @Test
    void emergencyRegistrationRejectsAnUnknownLocationThatAlsoSendsAPin() {
        DisasterEvent event = new DisasterEvent();
        event.setId(eventId);
        event.setStatus(DisasterStatus.ACTIVE);
        when(disasterEventRepository.findByIdForUpdate(eventId)).thenReturn(Optional.of(event));
        when(actingUser.require()).thenReturn(actor());
        EmergencyRegistrationDTO dto = new EmergencyRegistrationDTO();
        dto.setDisasterEventId(eventId.toString());
        dto.setLocationId(locationId.toString());
        dto.setLocationAccuracy(LocationAccuracy.UNKNOWN);
        dto.setEmergencyType(EmergencyType.FLOOD);
        dto.setAssistanceType(AssistanceType.RESCUE);
        dto.setDescription("Pin and unknown");
        dto.setNumberOfPeople(1);
        dto.setCondition(VictimCondition.STABLE);

        assertThatThrownBy(() -> service.registerEmergency(dto))
                .isInstanceOf(CustomException.class)
                .hasMessage("A disaster-area or unknown location cannot store a victim pin");
    }

    @Test
    void updateFromDisasterAreaToExactRecordsTheLocationChange() {
        VictimRequest stored = storedRequest(RequestStatus.PENDING, VictimCondition.STABLE, EmergencyType.OTHER, 1);
        stored.setLocation(null);
        stored.setLocationAccuracy(LocationAccuracy.DISASTER_AREA);
        stubLocked(stored);
        when(victimRequestRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        GeoLocation point = new GeoLocation();
        point.setId(locationId);
        point.setLatitude(6.95);
        point.setLongitude(79.95);
        point.setAddress("Junction");
        point.setDistrict("Colombo");
        point.setProvince("Western");
        when(geoLocationRepository.findById(locationId)).thenReturn(Optional.of(point));
        UUID ownedId = UUID.fromString("eeeeeeee-eeee-eeee-eeee-eeeeeeeeeee1");
        when(geoLocationRepository.save(any(GeoLocation.class))).thenAnswer(invocation -> {
            GeoLocation copy = invocation.getArgument(0);
            copy.setId(ownedId);
            return copy;
        });

        VictimRequestDTO dto = statusUpdate(RequestStatus.PENDING);
        dto.setLocationAccuracy(LocationAccuracy.EXACT);
        dto.setLocationId(locationId.toString());
        dto.setLocationSource(LocationSource.MANUAL_MAP);
        dto.setLocationChangeReason("Officer corrected the pin");

        VictimRequestDTO updated = service.updateVictimRequest(requestId, dto);

        assertThat(updated.getLocationAccuracy()).isEqualTo(LocationAccuracy.EXACT);
        assertThat(updated.getLocationId()).isEqualTo(ownedId.toString());
        assertThat(updated.getLocationId()).isNotEqualTo(locationId.toString());
        assertThat(updated.getCaptureSource()).isEqualTo(LocationSource.MANUAL_MAP);
        assertThat(updated.getLatitude()).isEqualTo(6.95);
        assertThat(updated.getLongitude()).isEqualTo(79.95);
        ArgumentCaptor<VictimRequestEvent> event = ArgumentCaptor.forClass(VictimRequestEvent.class);
        verify(victimRequestEventRepository).save(event.capture());
        assertThat(event.getValue().getChangeKind()).isEqualTo(LocationChangeKind.STAFF_CORRECTION);
        assertThat(event.getValue().getActor().getId()).isEqualTo(actor().getId());
        assertThat(event.getValue().getPreviousLatitude()).isNull();
        assertThat(event.getValue().getPreviousLongitude()).isNull();
        assertThat(event.getValue().getPreviousAccuracy()).isEqualTo(LocationAccuracy.DISASTER_AREA);
        assertThat(event.getValue().getNewLatitude()).isEqualTo(6.95);
        assertThat(event.getValue().getNewLongitude()).isEqualTo(79.95);
        assertThat(event.getValue().getNewAccuracy()).isEqualTo(LocationAccuracy.EXACT);
        assertThat(event.getValue().getCaptureSource()).isEqualTo(LocationSource.MANUAL_MAP);
        assertThat(event.getValue().getReason()).isEqualTo("Officer corrected the pin");
    }

    @Test
    void correctionKeepsTheOriginalCaptureSource() {
        VictimRequest stored = storedRequest(RequestStatus.PENDING, VictimCondition.STABLE, EmergencyType.OTHER, 1);
        GeoLocation current = locatedPin(locationId, 6.91, 79.85);
        stored.setLocation(current);
        stored.setLocationAccuracy(LocationAccuracy.EXACT);
        stored.setCaptureSource(LocationSource.DEVICE_GPS);
        stubLocked(stored);
        when(victimRequestRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        UUID ownedId = UUID.fromString("eeeeeeee-eeee-eeee-eeee-eeeeeeeeeee2");
        when(geoLocationRepository.save(any(GeoLocation.class))).thenAnswer(invocation -> {
            GeoLocation copy = invocation.getArgument(0);
            copy.setId(ownedId);
            return copy;
        });

        VictimRequestDTO dto = statusUpdate(RequestStatus.PENDING);
        dto.setLatitude(6.96);
        dto.setLongitude(79.96);
        dto.setAddress("Corrected junction");
        dto.setDistrict("Colombo");
        dto.setProvince("Western");
        dto.setLocationSource(LocationSource.MANUAL_MAP);
        dto.setLocationChangeReason("GPS was on the wrong side of the road");

        VictimRequestDTO updated = service.updateVictimRequest(requestId, dto);

        assertThat(updated.getCaptureSource()).isEqualTo(LocationSource.DEVICE_GPS);
        assertThat(updated.getLatitude()).isEqualTo(6.96);
        ArgumentCaptor<VictimRequestEvent> event = ArgumentCaptor.forClass(VictimRequestEvent.class);
        verify(victimRequestEventRepository).save(event.capture());
        assertThat(event.getValue().getCaptureSource()).isEqualTo(LocationSource.DEVICE_GPS);
        assertThat(event.getValue().getPreviousLatitude()).isEqualTo(6.91);
        assertThat(event.getValue().getNewLatitude()).isEqualTo(6.96);
        assertThat(event.getValue().getActor().getId()).isEqualTo(actor().getId());
    }

    @Test
    void updateFollowsTheResponseWorkflow() {
        VictimRequest stored = storedRequest(RequestStatus.PENDING, VictimCondition.STABLE, EmergencyType.OTHER, 1);
        stubLocked(stored);
        when(victimRequestRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        when(resourceReservationRepository.existsByVictimRequest_IdAndStatus(requestId, ReservationStatus.ALLOCATED))
                .thenReturn(true);

        assertThat(service.updateVictimRequest(requestId, statusUpdate(RequestStatus.ASSIGNED)).getStatus())
                .isEqualTo(RequestStatus.ASSIGNED);
        assertThat(service.updateVictimRequest(requestId, statusUpdate(RequestStatus.IN_PROGRESS)).getStatus())
                .isEqualTo(RequestStatus.IN_PROGRESS);
        VictimRequestDTO completed = service.updateVictimRequest(requestId, statusUpdate(RequestStatus.COMPLETED));

        assertThat(completed.getStatus()).isEqualTo(RequestStatus.COMPLETED);
        assertThat(completed.getPriorityLevel()).isEqualTo(PriorityLevel.LOW);
    }

    @Test
    void updateRejectsCompletionWithoutAVerifiedAllocation() {
        VictimRequest stored = storedRequest(RequestStatus.IN_PROGRESS, VictimCondition.INJURED, EmergencyType.FLOOD, 5);
        stubLocked(stored);

        assertThatThrownBy(() -> service.updateVictimRequest(requestId, statusUpdate(RequestStatus.COMPLETED)))
                .isInstanceOf(CustomException.class)
                .hasMessage("Victim request cannot be completed without a verified resource allocation");

        assertThat(stored.getStatus()).isEqualTo(RequestStatus.IN_PROGRESS);
        verify(victimRequestRepository, never()).save(any());
    }

    @Test
    void updateAllowsCancellationBeforeTheRequestIsClosed() {
        VictimRequest stored = storedRequest(RequestStatus.ASSIGNED, VictimCondition.INJURED, EmergencyType.FLOOD, 10);
        stubLocked(stored);
        when(victimRequestRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        VictimRequestDTO cancelled = service.updateVictimRequest(requestId, statusUpdate(RequestStatus.CANCELLED));

        assertThat(cancelled.getStatus()).isEqualTo(RequestStatus.CANCELLED);
        assertThat(cancelled.getPriorityLevel()).isEqualTo(PriorityLevel.LOW);
    }

    @Test
    void updateRejectsCancellationWhileARescueMissionIsActive() {
        VictimRequest stored = storedRequest(RequestStatus.ASSIGNED, VictimCondition.INJURED, EmergencyType.FLOOD, 10);
        stubLocked(stored);
        when(rescueMissionRepository.lockActiveIds(requestId)).thenReturn(List.of(new byte[16]));

        assertThatThrownBy(() -> service.updateVictimRequest(requestId, statusUpdate(RequestStatus.CANCELLED)))
                .isInstanceOf(CustomException.class)
                .hasMessage("Victim request cannot be cancelled while a rescue mission is active");

        assertThat(stored.getStatus()).isEqualTo(RequestStatus.ASSIGNED);
        verify(victimRequestRepository, never()).save(any());
    }

    @Test
    void updateRejectsSkippedAndBackwardTransitionsWithoutPersisting() {
        VictimRequest stored = storedRequest(RequestStatus.PENDING, VictimCondition.STABLE, EmergencyType.OTHER, 1);
        stored.setDescription("original");
        stubLocked(stored);

        VictimRequestDTO dto = statusUpdate(RequestStatus.COMPLETED);
        dto.setDescription("should not stick");
        dto.setCondition(VictimCondition.CRITICAL);
        dto.setPriorityLevel(PriorityLevel.CRITICAL);
        dto.setSeverityScore(100.0);

        assertThatThrownBy(() -> service.updateVictimRequest(requestId, dto))
                .isInstanceOf(CustomException.class)
                .hasMessage("Invalid victim request status transition from PENDING to COMPLETED");

        assertThatThrownBy(() -> service.updateVictimRequest(requestId, statusUpdate(RequestStatus.IN_PROGRESS)))
                .isInstanceOf(CustomException.class)
                .hasMessage("Invalid victim request status transition from PENDING to IN_PROGRESS");

        assertThat(stored.getStatus()).isEqualTo(RequestStatus.PENDING);
        assertThat(stored.getDescription()).isEqualTo("original");
        assertThat(stored.getCondition()).isEqualTo(VictimCondition.STABLE);
        assertThat(stored.getPriorityLevel()).isEqualTo(PriorityLevel.LOW);
        verify(victimRequestRepository, never()).save(any());
    }

    @Test
    void updateRejectsChangesToAClosedRequest() {
        VictimRequest stored = storedRequest(RequestStatus.COMPLETED, VictimCondition.STABLE, EmergencyType.OTHER, 1);
        stubLocked(stored);

        assertThatThrownBy(() -> service.updateVictimRequest(requestId, statusUpdate(RequestStatus.PENDING)))
                .isInstanceOf(CustomException.class)
                .hasMessage("Invalid victim request status transition from COMPLETED to PENDING");
        verify(victimRequestRepository, never()).save(any());
    }

    @Test
    void updateKeepsClientPriorityAndRecalculatesWhenSeverityInputsChange() {
        VictimRequest stored = storedRequest(RequestStatus.PENDING, VictimCondition.STABLE, EmergencyType.OTHER, 1);
        stubLocked(stored);
        when(victimRequestRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        VictimRequestDTO sameStatus = statusUpdate(RequestStatus.PENDING);
        sameStatus.setDescription("Updated note");
        sameStatus.setPriorityLevel(PriorityLevel.CRITICAL);
        sameStatus.setSeverityScore(100.0);

        VictimRequestDTO unchanged = service.updateVictimRequest(requestId, sameStatus);
        assertThat(unchanged.getDescription()).isEqualTo("Updated note");
        assertThat(unchanged.getPriorityLevel()).isEqualTo(PriorityLevel.LOW);
        assertThat(unchanged.getSeverityScore()).isEqualTo(30.0);
        assertThat(unchanged.getStatus()).isEqualTo(RequestStatus.PENDING);

        VictimRequestDTO escalated = statusUpdate(RequestStatus.ASSIGNED);
        escalated.setCondition(VictimCondition.CRITICAL);
        escalated.setEmergencyType(EmergencyType.TSUNAMI);
        escalated.setNumberOfPeople(20);
        escalated.setPriorityLevel(PriorityLevel.LOW);
        escalated.setSeverityScore(1.0);

        VictimRequestDTO updated = service.updateVictimRequest(requestId, escalated);
        assertThat(updated.getStatus()).isEqualTo(RequestStatus.ASSIGNED);
        assertThat(updated.getSeverityScore()).isEqualTo(100.0);
        assertThat(updated.getPriorityLevel()).isEqualTo(PriorityLevel.CRITICAL);
    }

    @Test
    void openListOrdersByUrgencyThenRegistrationTimeThenId() {
        LocalDateTime earlier = LocalDateTime.of(2026, 1, 1, 8, 0);
        LocalDateTime later = earlier.plusHours(2);
        UUID lowId = UUID.fromString("00000000-0000-0000-0000-000000000001");
        UUID highId = UUID.fromString("00000000-0000-0000-0000-000000000002");
        UUID criticalId = UUID.fromString("00000000-0000-0000-0000-000000000003");
        UUID sameTimeLowerId = UUID.fromString("00000000-0000-0000-0000-000000000004");
        UUID sameTimeHigherId = UUID.fromString("00000000-0000-0000-0000-000000000005");

        VictimRequest olderLow = openRequest(lowId, PriorityLevel.LOW, earlier, RequestStatus.PENDING);
        VictimRequest newerCritical = openRequest(criticalId, PriorityLevel.CRITICAL, later, RequestStatus.IN_PROGRESS);
        VictimRequest newerHigh = openRequest(highId, PriorityLevel.HIGH, later, RequestStatus.ASSIGNED);
        VictimRequest tiedLowerId = openRequest(sameTimeLowerId, PriorityLevel.MEDIUM, earlier, RequestStatus.PENDING);
        VictimRequest tiedHigherId = openRequest(sameTimeHigherId, PriorityLevel.MEDIUM, earlier, RequestStatus.ASSIGNED);
        VictimRequest closed = openRequest(UUID.randomUUID(), PriorityLevel.CRITICAL, earlier, RequestStatus.COMPLETED);
        VictimRequest missingPriority = openRequest(UUID.randomUUID(), null, earlier, RequestStatus.PENDING);

        when(victimRequestRepository.findByStatusIn(List.of(
                RequestStatus.PENDING, RequestStatus.ASSIGNED, RequestStatus.IN_PROGRESS)))
                .thenReturn(List.of(olderLow, closed, tiedHigherId, newerHigh, missingPriority, tiedLowerId, newerCritical));

        List<String> orderedIds = service.getOpenVictimRequestsByPriority().stream()
                .map(VictimRequestDTO::getId)
                .toList();

        assertThat(orderedIds).containsExactly(
                criticalId.toString(),
                highId.toString(),
                sameTimeLowerId.toString(),
                sameTimeHigherId.toString(),
                lowId.toString(),
                missingPriority.getId().toString()
        );
    }

    private void stubReferences() {
        DisasterEvent event = new DisasterEvent();
        event.setId(eventId);
        event.setStatus(DisasterStatus.ACTIVE);
        when(disasterEventRepository.findByIdForUpdate(eventId)).thenReturn(Optional.of(event));
        when(geoLocationRepository.save(any(GeoLocation.class))).thenAnswer(invocation -> {
            GeoLocation location = invocation.getArgument(0);
            if (location.getId() == null) {
                location.setId(UUID.randomUUID());
            }
            return location;
        });
    }

    private void stubLocked(VictimRequest stored) {
        when(victimRequestRepository.findDisasterIdById(requestId)).thenReturn(Optional.of(eventId));
        when(actingUser.require()).thenReturn(actor());
        when(victimRequestRepository.findByIdForUpdate(requestId)).thenReturn(Optional.of(stored));
        lenient().when(rescueMissionRepository.lockActiveIds(requestId)).thenReturn(List.of());
    }

    private User actor() {
        User user = new User();
        user.setId(UUID.fromString("dddddddd-dddd-dddd-dddd-ddddddddddd1"));
        return user;
    }

    private VictimRequestDTO requestDto() {
        VictimRequestDTO dto = new VictimRequestDTO();
        dto.setEmergencyType(EmergencyType.OTHER);
        dto.setAssistanceType(AssistanceType.RESCUE);
        dto.setDescription("One person needs assistance");
        dto.setNumberOfPeople(1);
        dto.setCondition(VictimCondition.STABLE);
        dto.setContactName("Nimal Perera");
        dto.setContactNumber("0712345678");
        dto.setStatus(RequestStatus.PENDING);
        dto.setDisasterEventId(eventId.toString());
        dto.setLatitude(6.91);
        dto.setLongitude(79.85);
        dto.setAddress("Junction");
        dto.setDistrict("Colombo");
        dto.setProvince("Western");
        dto.setLocationSource(LocationSource.DEVICE_GPS);
        return dto;
    }

    private GeoLocation locatedPin(UUID id, double latitude, double longitude) {
        GeoLocation location = new GeoLocation();
        location.setId(id);
        location.setLatitude(latitude);
        location.setLongitude(longitude);
        location.setAddress("Junction");
        location.setDistrict("Colombo");
        location.setProvince("Western");
        return location;
    }

    private VictimRequestDTO statusUpdate(RequestStatus status) {
        VictimRequestDTO dto = new VictimRequestDTO();
        dto.setStatus(status);
        return dto;
    }

    private VictimRequest storedRequest(
            RequestStatus status,
            VictimCondition condition,
            EmergencyType emergencyType,
            int numberOfPeople
    ) {
        VictimRequest request = openRequest(requestId, null, LocalDateTime.of(2026, 1, 1, 9, 0), status);
        request.setCondition(condition);
        request.setEmergencyType(emergencyType);
        request.setNumberOfPeople(numberOfPeople);
        request.setSeverityScore(30.0);
        request.setPriorityLevel(PriorityLevel.LOW);
        return request;
    }

    private VictimRequest openRequest(
            UUID id,
            PriorityLevel priorityLevel,
            LocalDateTime createdAt,
            RequestStatus status
    ) {
        DisasterEvent event = new DisasterEvent();
        event.setId(eventId);
        GeoLocation location = new GeoLocation();
        location.setId(locationId);

        VictimRequest request = new VictimRequest();
        request.setId(id);
        request.setEmergencyType(EmergencyType.FLOOD);
        request.setAssistanceType(AssistanceType.RESCUE);
        request.setDescription("Help needed");
        request.setNumberOfPeople(2);
        request.setCondition(VictimCondition.INJURED);
        request.setContactName("Kamal Silva");
        request.setContactNumber("0771234567");
        request.setPriorityLevel(priorityLevel);
        request.setStatus(status);
        request.setCreatedAt(createdAt);
        request.setDisasterEvent(event);
        request.setLocation(location);
        return request;
    }
}
