package lk.ijse.drras.service.impl;
import lk.ijse.drras.service.user.ActingUser;
import lk.ijse.drras.service.geo.impl.GeoLocationServiceImpl;


import lk.ijse.drras.dto.geo.GeoLocationDTO;
import lk.ijse.drras.entity.geo.GeoLocation;
import lk.ijse.drras.entity.geo.GeoLocationEvent;
import lk.ijse.drras.entity.user.User;
import lk.ijse.drras.exception.ConflictException;
import lk.ijse.drras.exception.CustomException;
import lk.ijse.drras.repository.disaster.DisasterEventRepository;
import lk.ijse.drras.repository.disaster.DisasterZoneRepository;
import lk.ijse.drras.repository.geo.GeoLocationEventRepository;
import lk.ijse.drras.repository.geo.GeoLocationRepository;
import lk.ijse.drras.repository.inventory.InventoryRepository;
import lk.ijse.drras.repository.shelter.ShelterRepository;
import lk.ijse.drras.repository.victim.VictimRequestRepository;
import lk.ijse.drras.repository.WeatherDataRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GeoLocationServiceImplTest {

    @Mock private GeoLocationRepository geoLocationRepository;
    @Mock private GeoLocationEventRepository geoLocationEventRepository;
    @Mock private DisasterEventRepository disasterEventRepository;
    @Mock private DisasterZoneRepository disasterZoneRepository;
    @Mock private ShelterRepository shelterRepository;
    @Mock private VictimRequestRepository victimRequestRepository;
    @Mock private WeatherDataRepository weatherDataRepository;
    @Mock private InventoryRepository inventoryRepository;
    @Mock private ActingUser actingUser;

    private GeoLocationServiceImpl service;

    private final UUID locationId = UUID.fromString("bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbb1");
    private final UUID actorId = UUID.fromString("dddddddd-dddd-dddd-dddd-ddddddddddd1");

    @BeforeEach
    void setUp() {
        service = new GeoLocationServiceImpl(
                geoLocationRepository,
                geoLocationEventRepository,
                disasterEventRepository,
                disasterZoneRepository,
                shelterRepository,
                victimRequestRepository,
                weatherDataRepository,
                inventoryRepository,
                actingUser
        );
    }

    @AfterEach
    void clearSecurity() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void createRejectsAnOutOfRangeCoordinate() {
        GeoLocationDTO dto = pin();
        dto.setLongitude(180.1);

        assertThatThrownBy(() -> service.createGeoLocation(dto))
                .isInstanceOf(CustomException.class)
                .hasMessage("Latitude must be between -90 and 90 and longitude between -180 and 180");
        verify(geoLocationRepository, never()).save(any());
    }

    @Test
    void sharedCoordinateUpdateIsRejected() {
        GeoLocation stored = storedPin();
        when(geoLocationRepository.findById(locationId)).thenReturn(Optional.of(stored));
        referenceCounts(1, 0, 1, 0, 0, 0);
        GeoLocationDTO dto = pin();
        dto.setLatitude(7.1);

        assertThatThrownBy(() -> service.updateGeoLocation(locationId, dto))
                .isInstanceOf(ConflictException.class)
                .hasMessage("A shared location's coordinates cannot be changed. Move the individual record instead.");
        assertThat(stored.getLatitude()).isEqualTo(6.9);
        verify(geoLocationEventRepository, never()).save(any());
    }

    @Test
    void officerCannotRewriteASharedAddress() {
        signIn("ROLE_OFFICER");
        GeoLocation stored = storedPin();
        when(geoLocationRepository.findById(locationId)).thenReturn(Optional.of(stored));
        referenceCounts(0, 0, 2, 0, 0, 0);
        GeoLocationDTO dto = pin();
        dto.setAddress("Renamed road");
        dto.setConfirmSharedUpdate(true);
        dto.setReason("Sign was wrong");

        assertThatThrownBy(() -> service.updateGeoLocation(locationId, dto))
                .isInstanceOf(AccessDeniedException.class)
                .hasMessage("Only an administrator can update a shared location address");
        assertThat(stored.getAddress()).isEqualTo("Harbor road");
        verify(geoLocationEventRepository, never()).save(any());
    }

    @Test
    void administratorSharedAddressUpdateRecordsTheOfficer() {
        signIn("ROLE_ADMIN");
        GeoLocation stored = storedPin();
        when(geoLocationRepository.findById(locationId)).thenReturn(Optional.of(stored));
        when(geoLocationRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        when(actingUser.require()).thenReturn(actor());
        referenceCounts(0, 0, 2, 0, 0, 0);
        GeoLocationDTO dto = pin();
        dto.setAddress("Renamed road");
        dto.setConfirmSharedUpdate(true);
        dto.setReason("Sign was wrong");

        GeoLocationDTO updated = service.updateGeoLocation(locationId, dto);

        assertThat(updated.getAddress()).isEqualTo("Renamed road");
        assertThat(updated.getLatitude()).isEqualTo(6.9);
        ArgumentCaptor<GeoLocationEvent> event = ArgumentCaptor.forClass(GeoLocationEvent.class);
        verify(geoLocationEventRepository).save(event.capture());
        assertThat(event.getValue().getActor().getId()).isEqualTo(actorId);
        assertThat(event.getValue().getPreviousAddress()).isEqualTo("Harbor road");
        assertThat(event.getValue().getNewAddress()).isEqualTo("Renamed road");
        assertThat(event.getValue().getPreviousLatitude()).isEqualTo(6.9);
        assertThat(event.getValue().getNewLatitude()).isEqualTo(6.9);
        assertThat(event.getValue().getReason()).isEqualTo("Sign was wrong");
    }

    @Test
    void soleOwnerCoordinateUpdateRecordsTheOfficer() {
        signIn("ROLE_OFFICER");
        GeoLocation stored = storedPin();
        when(geoLocationRepository.findById(locationId)).thenReturn(Optional.of(stored));
        when(geoLocationRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        when(actingUser.require()).thenReturn(actor());
        referenceCounts(0, 0, 1, 0, 0, 0);
        GeoLocationDTO dto = pin();
        dto.setLatitude(7.2);
        dto.setReason("Marker was one street north");

        service.updateGeoLocation(locationId, dto);

        assertThat(stored.getLatitude()).isEqualTo(7.2);
        ArgumentCaptor<GeoLocationEvent> event = ArgumentCaptor.forClass(GeoLocationEvent.class);
        verify(geoLocationEventRepository).save(event.capture());
        assertThat(event.getValue().getActor().getId()).isEqualTo(actorId);
        assertThat(event.getValue().getPreviousLatitude()).isEqualTo(6.9);
        assertThat(event.getValue().getNewLatitude()).isEqualTo(7.2);
        assertThat(event.getValue().getReason()).isEqualTo("Marker was one street north");
    }

    @Test
    void referencedDeleteIsRejectedWithoutNamingPeople() {
        when(geoLocationRepository.findById(locationId)).thenReturn(Optional.of(storedPin()));
        when(geoLocationEventRepository.existsByGeoLocation_Id(locationId)).thenReturn(false);
        referenceCounts(0, 0, 0, 2, 0, 0);

        assertThatThrownBy(() -> service.deleteGeoLocation(locationId))
                .isInstanceOf(ConflictException.class)
                .hasMessage("Geo location is referenced by 2 victim requests");
        verify(geoLocationRepository, never()).delete(any());
    }

    @Test
    void historyPreventsDeletion() {
        when(geoLocationRepository.findById(locationId)).thenReturn(Optional.of(storedPin()));
        when(geoLocationEventRepository.existsByGeoLocation_Id(locationId)).thenReturn(true);

        assertThatThrownBy(() -> service.deleteGeoLocation(locationId))
                .isInstanceOf(ConflictException.class)
                .hasMessage("Geo location history cannot be deleted");
        verify(geoLocationRepository, never()).delete(any());
    }

    private void referenceCounts(long disasters, long zones, long shelters, long victims, long weather, long inventory) {
        when(disasterEventRepository.countByLocation_Id(locationId)).thenReturn(disasters);
        when(disasterZoneRepository.countByLocation_Id(locationId)).thenReturn(zones);
        when(shelterRepository.countByLocation_Id(locationId)).thenReturn(shelters);
        when(victimRequestRepository.countByLocation_Id(locationId)).thenReturn(victims);
        when(weatherDataRepository.countByLocation_Id(locationId)).thenReturn(weather);
        when(inventoryRepository.countByLocation_Id(locationId)).thenReturn(inventory);
    }

    private GeoLocation storedPin() {
        GeoLocation location = new GeoLocation();
        location.setId(locationId);
        location.setLatitude(6.9);
        location.setLongitude(79.8);
        location.setAddress("Harbor road");
        location.setDistrict("Colombo");
        location.setProvince("Western");
        return location;
    }

    private GeoLocationDTO pin() {
        GeoLocationDTO dto = new GeoLocationDTO();
        dto.setLatitude(6.9);
        dto.setLongitude(79.8);
        dto.setAddress("Harbor road");
        dto.setDistrict("Colombo");
        dto.setProvince("Western");
        return dto;
    }

    private User actor() {
        User user = new User();
        user.setId(actorId);
        return user;
    }

    private static void signIn(String role) {
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(
                "staff@drras.test",
                null,
                List.of(new SimpleGrantedAuthority(role))
        ));
    }
}
