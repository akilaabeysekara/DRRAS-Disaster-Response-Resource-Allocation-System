package lk.ijse.drras.service.impl;
import lk.ijse.drras.service.user.ActingUser;
import lk.ijse.drras.service.disaster.impl.DisasterEventServiceImpl;
import lk.ijse.drras.service.geo.LocationPins;


import lk.ijse.drras.dto.disaster.DisasterEventDTO;
import lk.ijse.drras.entity.disaster.DisasterEvent;
import lk.ijse.drras.entity.disaster.DisasterEventHistory;
import lk.ijse.drras.entity.geo.GeoLocation;
import lk.ijse.drras.entity.user.User;
import lk.ijse.drras.enums.disaster.DisasterEventType;
import lk.ijse.drras.enums.disaster.DisasterSeverity;
import lk.ijse.drras.enums.disaster.DisasterStatus;
import lk.ijse.drras.enums.disaster.EmergencyType;
import lk.ijse.drras.exception.ConflictException;
import lk.ijse.drras.exception.CustomException;
import lk.ijse.drras.exception.ResourceNotFoundException;
import lk.ijse.drras.repository.disaster.AlertRepository;
import lk.ijse.drras.repository.disaster.DamageReportRepository;
import lk.ijse.drras.repository.disaster.DisasterEventHistoryRepository;
import lk.ijse.drras.repository.disaster.DisasterEventRepository;
import lk.ijse.drras.repository.disaster.DisasterZoneRepository;
import lk.ijse.drras.repository.geo.GeoLocationRepository;
import lk.ijse.drras.repository.victim.VictimRequestRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DisasterEventServiceImplTest {

    @Mock private DisasterEventRepository disasterEventRepository;
    @Mock private DisasterEventHistoryRepository disasterEventHistoryRepository;
    @Mock private GeoLocationRepository geoLocationRepository;
    @Mock private DisasterZoneRepository disasterZoneRepository;
    @Mock private AlertRepository alertRepository;
    @Mock private DamageReportRepository damageReportRepository;
    @Mock private VictimRequestRepository victimRequestRepository;
    @Mock private ActingUser actingUser;

    private DisasterEventServiceImpl service;

    private final UUID eventId = UUID.fromString("aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaa1");
    private final UUID locationId = UUID.fromString("bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbb1");

    @BeforeEach
    void setUp() {
        service = new DisasterEventServiceImpl(
                disasterEventRepository,
                disasterEventHistoryRepository,
                geoLocationRepository,
                disasterZoneRepository,
                alertRepository,
                damageReportRepository,
                victimRequestRepository,
                actingUser,
                org.mockito.Mockito.mock(LocationPins.class)
        );
    }

    @Test
    void createMapsLegacyActiveFlagAndKeepsItInTheResponse() {
        stubActorAndLocation();
        when(disasterEventRepository.save(any())).thenAnswer(invocation -> {
            DisasterEvent event = invocation.getArgument(0);
            event.setId(eventId);
            return event;
        });

        DisasterEventDTO active = request();
        active.setActive(true);
        DisasterEventDTO created = service.createDisasterEvent(active);
        assertThat(created.getStatus()).isEqualTo(DisasterStatus.ACTIVE);
        assertThat(created.getActive()).isTrue();
        assertThat(created.getEndTime()).isNull();

        DisasterEventDTO inactive = request();
        inactive.setActive(false);
        DisasterEventDTO resolved = service.createDisasterEvent(inactive);
        assertThat(resolved.getStatus()).isEqualTo(DisasterStatus.RESOLVED);
        assertThat(resolved.getActive()).isFalse();
        assertThat(resolved.getEndTime()).isNotNull();
    }

    @Test
    void createRejectsConflictingStatusAndActiveFlag() {
        stubActorAndLocation();
        DisasterEventDTO dto = request();
        dto.setStatus(DisasterStatus.RESOLVED);
        dto.setActive(true);

        assertThatThrownBy(() -> service.createDisasterEvent(dto))
                .isInstanceOf(CustomException.class)
                .hasMessage("Active flag conflicts with disaster status");
        verify(disasterEventRepository, never()).save(any());
    }

    @Test
    void updateUsesTheLegacyAliasAndReopensAResolvedEvent() {
        stubActor();
        DisasterEvent event = stored(DisasterStatus.ACTIVE);
        when(disasterEventRepository.findByIdForUpdate(eventId)).thenReturn(Optional.of(event));
        when(disasterEventRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        DisasterEventDTO resolve = request();
        resolve.setActive(false);
        DisasterEventDTO resolved = service.updateDisasterEvent(eventId, resolve);
        assertThat(resolved.getStatus()).isEqualTo(DisasterStatus.RESOLVED);
        assertThat(resolved.getActive()).isFalse();
        assertThat(resolved.getEndTime()).isNotNull();

        event.setStatus(DisasterStatus.RESOLVED);
        DisasterEventDTO reopen = request();
        reopen.setActive(true);
        DisasterEventDTO reopened = service.updateDisasterEvent(eventId, reopen);
        assertThat(reopened.getStatus()).isEqualTo(DisasterStatus.ACTIVE);
        assertThat(reopened.getActive()).isTrue();
        assertThat(reopened.getEndTime()).isNull();

        ArgumentCaptor<DisasterEventHistory> history = ArgumentCaptor.forClass(DisasterEventHistory.class);
        verify(disasterEventHistoryRepository, org.mockito.Mockito.atLeastOnce()).save(history.capture());
        assertThat(history.getAllValues()).extracting(DisasterEventHistory::getEventType)
                .contains(DisasterEventType.RESOLVED, DisasterEventType.REOPENED);
    }

    @Test
    void dismissedEventCannotBeReactivatedThroughTheActiveAlias() {
        stubActor();
        DisasterEvent event = stored(DisasterStatus.DISMISSED);
        when(disasterEventRepository.findByIdForUpdate(eventId)).thenReturn(Optional.of(event));

        DisasterEventDTO dto = request();
        dto.setActive(true);

        assertThatThrownBy(() -> service.updateDisasterEvent(eventId, dto))
                .isInstanceOf(ConflictException.class)
                .hasMessage("Dismissed disaster event cannot be reactivated");
        verify(disasterEventRepository, never()).save(any());
    }

    @Test
    void omittedSeverityIsKeptAndAnIllegalTransitionIsRejected() {
        stubActor();
        DisasterEvent event = stored(DisasterStatus.ACTIVE);
        event.setSeverity(DisasterSeverity.HIGH);
        when(disasterEventRepository.findByIdForUpdate(eventId)).thenReturn(Optional.of(event));

        DisasterEventDTO dto = request();
        dto.setStatus(DisasterStatus.ACTIVE);
        dto.setSeverity(null);

        DisasterEventDTO updated = service.updateDisasterEvent(eventId, dto);
        assertThat(updated.getSeverity()).isEqualTo(DisasterSeverity.HIGH);
        assertThat(updated.getStatus()).isEqualTo(DisasterStatus.ACTIVE);

        dto.setStatus(DisasterStatus.UNVERIFIED);
        assertThatThrownBy(() -> service.updateDisasterEvent(eventId, dto))
                .isInstanceOf(CustomException.class)
                .hasMessage("Invalid disaster status transition from ACTIVE to UNVERIFIED");
    }

    @Test
    void readEventKeepsDistrictAndLeavesCoordinatesUnset() {
        DisasterEvent event = stored(DisasterStatus.ACTIVE);
        event.getLocation().setDistrict("Kandy");
        event.getLocation().setLatitude(7.2906);
        event.getLocation().setLongitude(80.6337);
        event.getLocation().setAddress("River road");
        when(disasterEventRepository.findById(eventId)).thenReturn(Optional.of(event));

        DisasterEventDTO dto = service.getDisasterEventById(eventId);

        assertThat(dto.getDistrict()).isEqualTo("Kandy");
        assertThat(dto.getLatitude()).isNull();
        assertThat(dto.getLongitude()).isNull();
        assertThat(dto.getAddress()).isNull();
    }

    @Test
    void missingEventIsNotFound() {
        when(disasterEventRepository.findById(eventId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getDisasterEventById(eventId))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Disaster event not found");
    }

    @Test
    void historyBlocksDeletion() {
        DisasterEvent event = stored(DisasterStatus.ACTIVE);
        when(disasterEventRepository.findByIdForUpdate(eventId)).thenReturn(Optional.of(event));
        when(disasterEventHistoryRepository.existsByDisasterEvent_Id(eventId)).thenReturn(true);

        assertThatThrownBy(() -> service.deleteDisasterEvent(eventId))
                .isInstanceOf(CustomException.class)
                .hasMessage("Disaster history cannot be deleted");
        verify(disasterEventRepository, never()).delete(any());
    }

    private void stubActorAndLocation() {
        stubActor();
        GeoLocation location = new GeoLocation();
        location.setId(locationId);
        when(geoLocationRepository.findById(locationId)).thenReturn(Optional.of(location));
    }

    private void stubActor() {
        User actor = new User();
        actor.setId(UUID.fromString("cccccccc-cccc-cccc-cccc-ccccccccccc1"));
        when(actingUser.require()).thenReturn(actor);
    }

    private DisasterEventDTO request() {
        DisasterEventDTO dto = new DisasterEventDTO();
        dto.setDisasterType(EmergencyType.FLOOD);
        dto.setDescription("River flood");
        dto.setStartTime(LocalDateTime.of(2026, 1, 1, 6, 0));
        dto.setLocationId(locationId.toString());
        return dto;
    }

    private DisasterEvent stored(DisasterStatus status) {
        GeoLocation location = new GeoLocation();
        location.setId(locationId);
        DisasterEvent event = new DisasterEvent();
        event.setId(eventId);
        event.setDisasterType(EmergencyType.FLOOD);
        event.setDescription("River flood");
        event.setStartTime(LocalDateTime.of(2026, 1, 1, 6, 0));
        event.setStatus(status);
        event.setLocation(location);
        return event;
    }
}
