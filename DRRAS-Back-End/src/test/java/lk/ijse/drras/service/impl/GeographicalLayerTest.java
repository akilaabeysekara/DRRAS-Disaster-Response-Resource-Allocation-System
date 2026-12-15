package lk.ijse.drras.service.impl;
import lk.ijse.drras.service.user.ActingUser;
import lk.ijse.drras.service.disaster.impl.DisasterZoneServiceImpl;
import lk.ijse.drras.service.disaster.impl.SeverityScoringServiceImpl;
import lk.ijse.drras.service.geo.impl.GeoMapServiceImpl;
import lk.ijse.drras.service.geo.LocationPins;


import lk.ijse.drras.dto.geo.InventoryMapMarkerDTO;
import lk.ijse.drras.dto.disaster.RiskOverrideDTO;
import lk.ijse.drras.dto.geo.ShelterMapMarkerDTO;
import lk.ijse.drras.dto.disaster.ZoneRiskEventDTO;
import lk.ijse.drras.entity.disaster.DisasterEvent;
import lk.ijse.drras.entity.disaster.DisasterZone;
import lk.ijse.drras.entity.geo.GeoLocation;
import lk.ijse.drras.entity.inventory.Inventory;
import lk.ijse.drras.entity.Resource;
import lk.ijse.drras.entity.shelter.Shelter;
import lk.ijse.drras.entity.user.User;
import lk.ijse.drras.entity.disaster.ZoneRiskEvent;
import lk.ijse.drras.enums.disaster.DisasterSeverity;
import lk.ijse.drras.enums.disaster.EmergencyType;
import lk.ijse.drras.enums.ResourceType;
import lk.ijse.drras.enums.disaster.RiskLevel;
import lk.ijse.drras.enums.shelter.ShelterStatus;
import lk.ijse.drras.enums.disaster.VulnerabilityLevel;
import lk.ijse.drras.enums.disaster.ZoneRiskSource;
import lk.ijse.drras.exception.CustomException;
import lk.ijse.drras.repository.disaster.DisasterEventRepository;
import lk.ijse.drras.repository.disaster.DisasterZoneRepository;
import lk.ijse.drras.repository.geo.GeoLocationRepository;
import lk.ijse.drras.repository.inventory.InventoryRepository;
import lk.ijse.drras.repository.shelter.ShelterRepository;
import lk.ijse.drras.repository.disaster.ZoneRiskEventRepository;
import lk.ijse.drras.service.disaster.SeverityScoringService;
import lk.ijse.drras.service.geo.GeoQueryLimits;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GeographicalLayerTest {

    @Mock private DisasterZoneRepository disasterZoneRepository;
    @Mock private DisasterEventRepository disasterEventRepository;
    @Mock private GeoLocationRepository geoLocationRepository;
    @Mock private ZoneRiskEventRepository zoneRiskEventRepository;
    @Mock private ShelterRepository shelterRepository;
    @Mock private InventoryRepository inventoryRepository;
    @Mock private ActingUser actingUser;

    private final SeverityScoringService scoring = new SeverityScoringServiceImpl();

    @Test
    void overrideKeepsTheCalculatedScoreAndHistoryStaysAppendOnly() {
        DisasterZoneServiceImpl service = new DisasterZoneServiceImpl(
                disasterZoneRepository, disasterEventRepository, geoLocationRepository, scoring,
                new lk.ijse.drras.service.geo.PolygonValidator(new com.fasterxml.jackson.databind.ObjectMapper()),
                new LocationPins(geoLocationRepository), zoneRiskEventRepository, actingUser
        );
        DisasterZone zone = zone();
        User officer = new User();
        officer.setId(UUID.randomUUID());
        when(disasterZoneRepository.findByIdForUpdate(zone.getId())).thenReturn(Optional.of(zone));
        when(actingUser.require()).thenReturn(officer);
        when(zoneRiskEventRepository.findFirstByDisasterZone_IdOrderByCreatedAtDescIdDesc(zone.getId()))
                .thenReturn(Optional.empty());
        when(zoneRiskEventRepository.save(any())).thenAnswer(invocation -> {
            ZoneRiskEvent event = invocation.getArgument(0);
            event.setId(UUID.randomUUID());
            return event;
        });

        RiskOverrideDTO override = new RiskOverrideDTO();
        override.setRiskLevel(RiskLevel.CRITICAL);
        override.setReason("Field report");
        ZoneRiskEventDTO recorded = service.overrideRisk(zone.getId(), override);

        ArgumentCaptor<ZoneRiskEvent> captor = ArgumentCaptor.forClass(ZoneRiskEvent.class);
        verify(zoneRiskEventRepository).save(captor.capture());
        assertThat(captor.getValue().getSource()).isEqualTo(ZoneRiskSource.MANUAL);
        assertThat(captor.getValue().getCalculatedScore()).isEqualTo(scoring.assessZone(
                DisasterSeverity.HIGH, EmergencyType.FLOOD, 500, VulnerabilityLevel.MEDIUM).score());
        assertThat(captor.getValue().getNewLevel()).isEqualTo(RiskLevel.CRITICAL);
        assertThat(recorded.getActorId()).isEqualTo(officer.getId());
        assertThat(scoring.assessZone(DisasterSeverity.HIGH, EmergencyType.FLOOD, 500, VulnerabilityLevel.MEDIUM).level())
                .isNotEqualTo(RiskLevel.CRITICAL);

        when(zoneRiskEventRepository.findByDisasterZone_IdOrderByCreatedAtAscIdAsc(zone.getId()))
                .thenReturn(List.of(captor.getValue(), event(RiskLevel.HIGH, ZoneRiskSource.MANUAL), event(RiskLevel.MEDIUM, ZoneRiskSource.CALCULATED)));
        when(disasterZoneRepository.existsById(zone.getId())).thenReturn(true);
        assertThat(service.getRiskHistory(zone.getId())).hasSize(3);
    }

    @Test
    void manualRiskCannotBeUnassessed() {
        DisasterZoneServiceImpl service = new DisasterZoneServiceImpl(
                disasterZoneRepository, disasterEventRepository, geoLocationRepository, scoring,
                new lk.ijse.drras.service.geo.PolygonValidator(new com.fasterxml.jackson.databind.ObjectMapper()),
                new LocationPins(geoLocationRepository), zoneRiskEventRepository, actingUser
        );
        RiskOverrideDTO override = new RiskOverrideDTO();
        override.setRiskLevel(RiskLevel.UNASSESSED);
        override.setReason("Missing");
        assertThatThrownBy(() -> service.overrideRisk(UUID.randomUUID(), override))
                .isInstanceOf(CustomException.class)
                .hasMessage("A manual risk level cannot be unassessed");
    }

    @Test
    void defaultShelterLayerOmitsAClosedShelterWhenPeopleIsOmitted() {
        GeoMapServiceImpl service = map();
        Shelter closed = shelter(ShelterStatus.CLOSED, 10, 10);
        Shelter open = shelter(ShelterStatus.OPEN, 20, 19);
        when(shelterRepository.findMapCandidates(any(), any(), any(), any(), any(), any(), any()))
                .thenReturn(List.of(closed, open));

        List<ShelterMapMarkerDTO> markers = service.shelters(GeoQueryLimits.parse(
                null, null, null, null, "Colombo", null, null, null,
                null, null, null, null, null, null, null,
                EnumSet.of(GeoQueryLimits.Filter.DISTRICT, GeoQueryLimits.Filter.PROVINCE, GeoQueryLimits.Filter.STATUS)
        ), null);

        assertThat(markers).extracting(ShelterMapMarkerDTO::getStatus)
                .containsExactly(ShelterStatus.OPEN);
        assertThat(markers.get(0).getAvailableBeds()).isEqualTo(1);
    }

    @Test
    void availableQuantitySubtractsReservationsAndSkipsAnUnlocatedRow() {
        GeoMapServiceImpl service = map();
        Inventory reserved = stock(5, 5);
        Inventory partial = stock(8, 3);
        when(inventoryRepository.findLocatedCandidates(any(), any(), any(), any(), any(), any()))
                .thenReturn(List.of(reserved, partial));

        List<InventoryMapMarkerDTO> markers = service.inventory(GeoQueryLimits.parse(
                null, null, null, null, "Colombo", null, null, null,
                null, null, null, null, null, null, null,
                EnumSet.of(GeoQueryLimits.Filter.DISTRICT, GeoQueryLimits.Filter.PROVINCE)
        ));

        assertThat(markers).extracting(InventoryMapMarkerDTO::getAvailableQuantity).containsExactly(0, 5);
    }

    @Test
    void zoneFromAnotherDisasterIsRejected() {
        GeoMapServiceImpl service = map();
        DisasterZone zone = zone();
        when(disasterZoneRepository.findById(zone.getId())).thenReturn(Optional.of(zone));
        UUID otherDisaster = UUID.randomUUID();

        assertThatThrownBy(() -> service.victims(GeoQueryLimits.parse(
                null, null, otherDisaster.toString(), zone.getId().toString(), null, null, null, null,
                null, null, null, null, null, null, null,
                EnumSet.of(GeoQueryLimits.Filter.DISASTER, GeoQueryLimits.Filter.ZONE)
        ))).isInstanceOf(CustomException.class)
                .hasMessage("Zone does not belong to the requested disaster");
    }

    private GeoMapServiceImpl map() {
        return new GeoMapServiceImpl(
                org.mockito.Mockito.mock(lk.ijse.drras.repository.victim.VictimRequestRepository.class),
                org.mockito.Mockito.mock(lk.ijse.drras.repository.victim.RequestPersonRepository.class),
                org.mockito.Mockito.mock(lk.ijse.drras.repository.person.HouseholdMemberRepository.class),
                disasterZoneRepository, disasterEventRepository, shelterRepository, inventoryRepository,
                org.mockito.Mockito.mock(lk.ijse.drras.repository.WeatherDataRepository.class),
                geoLocationRepository, zoneRiskEventRepository,
                new lk.ijse.drras.service.geo.PolygonValidator(new com.fasterxml.jackson.databind.ObjectMapper()),
                scoring
        );
    }

    private DisasterZone zone() {
        GeoLocation location = new GeoLocation();
        location.setId(UUID.randomUUID());
        location.setLatitude(6.9);
        location.setLongitude(79.8);
        DisasterEvent event = new DisasterEvent();
        event.setId(UUID.randomUUID());
        event.setSeverity(DisasterSeverity.HIGH);
        event.setDisasterType(EmergencyType.FLOOD);
        DisasterZone zone = new DisasterZone();
        zone.setId(UUID.randomUUID());
        zone.setZoneName("North bank");
        zone.setAffectedPopulation(500);
        zone.setVulnerabilityLevel(VulnerabilityLevel.MEDIUM);
        zone.setDisasterEvent(event);
        zone.setLocation(location);
        zone.setBoundaryGeoJson("{\"type\":\"Polygon\",\"coordinates\":[[[79.7,6.8],[79.9,6.8],[79.9,7.0],[79.7,7.0],[79.7,6.8]]]}");
        return zone;
    }

    private static ZoneRiskEvent event(RiskLevel level, ZoneRiskSource source) {
        ZoneRiskEvent event = new ZoneRiskEvent();
        event.setId(UUID.randomUUID());
        event.setNewLevel(level);
        event.setSource(source);
        event.setCalculatedScore(55.0);
        return event;
    }

    private static Shelter shelter(ShelterStatus status, int capacity, int occupancy) {
        GeoLocation location = new GeoLocation();
        location.setLatitude(6.9);
        location.setLongitude(79.8);
        location.setDistrict("Colombo");
        location.setProvince("Western");
        Shelter shelter = new Shelter();
        shelter.setId(UUID.randomUUID());
        shelter.setStatus(status);
        shelter.setCapacity(capacity);
        shelter.setCurrentOccupancy(occupancy);
        shelter.setLocation(location);
        return shelter;
    }

    private static Inventory stock(int onHand, int reserved) {
        GeoLocation location = new GeoLocation();
        location.setLatitude(6.9);
        location.setLongitude(79.8);
        location.setDistrict("Colombo");
        location.setProvince("Western");
        Resource resource = new Resource();
        resource.setName("Water");
        resource.setType(ResourceType.FOOD);
        Inventory inventory = new Inventory();
        inventory.setId(UUID.randomUUID());
        inventory.setQuantityAvailable(onHand);
        inventory.setQuantityReserved(reserved);
        inventory.setLocation(location);
        inventory.setResource(resource);
        return inventory;
    }
}
