package lk.ijse.drras.service.geo.impl;

import lk.ijse.drras.dto.geo.DisasterMapMarkerDTO;
import lk.ijse.drras.dto.geo.InventoryMapMarkerDTO;
import lk.ijse.drras.dto.geo.LocationMapMarkerDTO;
import lk.ijse.drras.dto.geo.ShelterMapMarkerDTO;
import lk.ijse.drras.dto.geo.VictimMapMarkerDTO;
import lk.ijse.drras.dto.geo.WeatherMapMarkerDTO;
import lk.ijse.drras.dto.geo.ZoneMapMarkerDTO;
import lk.ijse.drras.dto.disaster.ZoneRisk;
import lk.ijse.drras.entity.disaster.DisasterEvent;
import lk.ijse.drras.entity.disaster.DisasterZone;
import lk.ijse.drras.entity.geo.GeoLocation;
import lk.ijse.drras.entity.person.HouseholdMember;
import lk.ijse.drras.entity.inventory.Inventory;
import lk.ijse.drras.entity.victim.RequestPerson;
import lk.ijse.drras.entity.shelter.Shelter;
import lk.ijse.drras.entity.victim.VictimRequest;
import lk.ijse.drras.entity.WeatherData;
import lk.ijse.drras.entity.disaster.ZoneRiskEvent;
import lk.ijse.drras.enums.disaster.DisasterStatus;
import lk.ijse.drras.enums.victim.RequestStatus;
import lk.ijse.drras.enums.disaster.RiskLevel;
import lk.ijse.drras.enums.shelter.ShelterStatus;
import lk.ijse.drras.enums.disaster.ZoneRiskSource;
import lk.ijse.drras.exception.CustomException;
import lk.ijse.drras.exception.ResourceNotFoundException;
import lk.ijse.drras.repository.disaster.DisasterEventRepository;
import lk.ijse.drras.repository.disaster.DisasterZoneRepository;
import lk.ijse.drras.repository.geo.GeoLocationRepository;
import lk.ijse.drras.repository.person.HouseholdMemberRepository;
import lk.ijse.drras.repository.inventory.InventoryRepository;
import lk.ijse.drras.repository.victim.RequestPersonRepository;
import lk.ijse.drras.repository.shelter.ShelterRepository;
import lk.ijse.drras.repository.victim.VictimRequestRepository;
import lk.ijse.drras.repository.WeatherDataRepository;
import lk.ijse.drras.repository.disaster.ZoneRiskEventRepository;
import lk.ijse.drras.service.geo.GeoMapService;
import lk.ijse.drras.service.disaster.SeverityScoringService;
import lk.ijse.drras.service.geo.GeoMath;
import lk.ijse.drras.service.geo.GeoQuery;
import lk.ijse.drras.service.geo.GeoQueryLimits;
import lk.ijse.drras.service.geo.PolygonValidator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class GeoMapServiceImpl implements GeoMapService {

    private final VictimRequestRepository victimRequestRepository;
    private final RequestPersonRepository requestPersonRepository;
    private final HouseholdMemberRepository householdMemberRepository;
    private final DisasterZoneRepository disasterZoneRepository;
    private final DisasterEventRepository disasterEventRepository;
    private final ShelterRepository shelterRepository;
    private final InventoryRepository inventoryRepository;
    private final WeatherDataRepository weatherDataRepository;
    private final GeoLocationRepository geoLocationRepository;
    private final ZoneRiskEventRepository zoneRiskEventRepository;
    private final PolygonValidator polygonValidator;
    private final SeverityScoringService severityScoringService;

    @Override
    @Transactional(readOnly = true)
    public List<VictimMapMarkerDTO> victims(GeoQuery query) {
        DisasterZone zone = loadZone(query);
        Double minLat = query.minLatitude();
        Double maxLat = query.maxLatitude();
        Double minLng = query.minLongitude();
        Double maxLng = query.maxLongitude();
        if (zone != null) {
            GeoMath.Box ring = polygonValidator.bounds(zone.getBoundaryGeoJson());
            if (minLat == null) {
                minLat = ring.minLatitude();
                maxLat = ring.maxLatitude();
                minLng = ring.minLongitude();
                maxLng = ring.maxLongitude();
            } else {
                minLat = Math.max(minLat, ring.minLatitude());
                maxLat = Math.min(maxLat, ring.maxLatitude());
                minLng = Math.max(minLng, ring.minLongitude());
                maxLng = Math.min(maxLng, ring.maxLongitude());
                if (minLat >= maxLat || minLng >= maxLng) {
                    return List.of();
                }
            }
        }
        List<VictimRequest> rows = victimRequestRepository.findMapCandidates(
                query.disasterEventId(), query.district(), query.province(), parseRequestStatus(query.status()),
                minLat, maxLat, minLng, maxLng
        );
        if (query.status() == null) {
            rows = rows.stream()
                    .filter(request -> request.getStatus() != null && request.getStatus().isOpen())
                    .toList();
        }
        if (query.hasRadius()) {
            rows = rows.stream().filter(request -> within(query, request.getLocation())).toList();
        }
        if (zone != null) {
            String boundary = zone.getBoundaryGeoJson();
            rows = rows.stream()
                    .filter(request -> polygonValidator.contains(
                            boundary, request.getLocation().getLongitude(), request.getLocation().getLatitude()))
                    .toList();
        }
        return GeoQueryLimits.page(rows, query).stream().map(this::toVictimMarker).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ZoneMapMarkerDTO> zones(GeoQuery query) {
        List<DisasterZone> rows = disasterZoneRepository.findMapCandidates(
                query.zoneId(), query.disasterEventId(), query.district(), query.province(),
                query.minLatitude(), query.maxLatitude(), query.minLongitude(), query.maxLongitude()
        );
        rows = rows.stream().filter(zone -> {
            DisasterEvent disaster = zone.getDisasterEvent();
            return disaster != null && disaster.getStatus() != null && disaster.getStatus().acceptsRequests();
        }).toList();
        if (query.hasRadius()) {
            rows = rows.stream().filter(zone -> within(query, zone.getLocation())).toList();
        }
        RiskLevel risk = parseRisk(query.riskLevel());
        if (risk != null) {
            rows = rows.stream().filter(zone -> effective(zone).level() == risk).toList();
        }
        return GeoQueryLimits.page(rows, query).stream().map(this::toZoneMarker).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<DisasterMapMarkerDTO> disasters(GeoQuery query) {
        List<DisasterEvent> rows = disasterEventRepository.findMapCandidates(
                query.disasterEventId(), query.district(), query.province(), parseDisasterStatus(query.status()),
                query.minLatitude(), query.maxLatitude(), query.minLongitude(), query.maxLongitude()
        );
        if (query.status() == null) {
            rows = rows.stream()
                    .filter(event -> event.getStatus() != null && event.getStatus().acceptsRequests())
                    .toList();
        }
        if (query.hasRadius()) {
            rows = rows.stream().filter(event -> within(query, event.getLocation())).toList();
        }
        return GeoQueryLimits.page(rows, query).stream().map(this::toDisasterMarker).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ShelterMapMarkerDTO> shelters(GeoQuery query, Integer people) {
        if (people != null && people < 1) {
            throw new CustomException("People count must be positive");
        }
        List<Shelter> rows = shelterRepository.findMapCandidates(
                query.district(), query.province(), parseShelterStatus(query.status()),
                query.minLatitude(), query.maxLatitude(), query.minLongitude(), query.maxLongitude()
        );
        if (query.status() == null) {
            rows = rows.stream()
                    .filter(shelter -> shelter.getStatus() != null && shelter.getStatus() != ShelterStatus.CLOSED)
                    .toList();
        }
        if (query.hasRadius()) {
            rows = rows.stream().filter(shelter -> within(query, shelter.getLocation())).toList();
        }
        if (people != null) {
            rows = rows.stream().filter(shelter -> beds(shelter) >= people).toList();
        }
        return GeoQueryLimits.page(rows, query).stream().map(this::toShelterMarker).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<InventoryMapMarkerDTO> inventory(GeoQuery query) {
        List<Inventory> rows = inventoryRepository.findLocatedCandidates(
                query.district(), query.province(),
                query.minLatitude(), query.maxLatitude(), query.minLongitude(), query.maxLongitude()
        );
        rows = rows.stream()
                .filter(row -> row.getQuantityAvailable() != null && row.getQuantityAvailable() > 0)
                .toList();
        if (query.hasRadius()) {
            rows = rows.stream().filter(row -> within(query, row.getLocation())).toList();
        }
        return GeoQueryLimits.page(rows, query).stream().map(this::toInventoryMarker).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<WeatherMapMarkerDTO> weather(GeoQuery query) {
        List<WeatherData> rows = latestWeather(weatherDataRepository.findLocatedCandidates(
                query.district(), query.province(),
                query.minLatitude(), query.maxLatitude(), query.minLongitude(), query.maxLongitude()
        ));
        if (query.hasRadius()) {
            rows = rows.stream().filter(row -> within(query, row.getLocation())).toList();
        }
        return GeoQueryLimits.page(rows, query).stream().map(this::toWeatherMarker).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<LocationMapMarkerDTO> locations(GeoQuery query) {
        List<GeoLocation> rows = geoLocationRepository.findMapCandidates(
                query.district(), query.province(),
                query.minLatitude(), query.maxLatitude(), query.minLongitude(), query.maxLongitude()
        );
        if (query.hasRadius()) {
            rows = rows.stream()
                    .filter(row -> GeoMath.distanceKm(query.latitude(), query.longitude(), row.getLatitude(), row.getLongitude()) <= query.radiusKm())
                    .toList();
        }
        return GeoQueryLimits.page(rows, query).stream().map(this::toLocationMarker).toList();
    }

    private static List<WeatherData> latestWeather(List<WeatherData> rows) {
        Map<UUID, WeatherData> latest = new LinkedHashMap<>();
        for (WeatherData row : rows) {
            GeoLocation location = row.getLocation();
            if (location == null || location.getId() == null) {
                continue;
            }
            WeatherData current = latest.get(location.getId());
            if (current == null || isNewer(row, current)) {
                latest.put(location.getId(), row);
            }
        }
        return List.copyOf(latest.values());
    }

    private static boolean isNewer(WeatherData candidate, WeatherData current) {
        if (candidate.getRecordedAt() == null) {
            return false;
        }
        return current.getRecordedAt() == null || candidate.getRecordedAt().isAfter(current.getRecordedAt());
    }

    private DisasterZone loadZone(GeoQuery query) {
        if (query.zoneId() == null) {
            return null;
        }
        DisasterZone zone = disasterZoneRepository.findById(query.zoneId())
                .orElseThrow(() -> new ResourceNotFoundException("Disaster zone not found"));
        if (query.disasterEventId() != null && !zone.getDisasterEvent().getId().equals(query.disasterEventId())) {
            throw new CustomException("Zone does not belong to the requested disaster");
        }
        if (zone.getBoundaryGeoJson() == null || zone.getBoundaryGeoJson().isBlank()) {
            throw new CustomException("Zone has no boundary");
        }
        return zone;
    }

    private VictimMapMarkerDTO toVictimMarker(VictimRequest request) {
        VictimMapMarkerDTO marker = new VictimMapMarkerDTO();
        marker.setId(request.getId());
        marker.setHouseholdId(sharedHousehold(request.getId()));
        marker.setStatus(request.getStatus());
        marker.setPriorityLevel(request.getPriorityLevel());
        marker.setSeverityScore(request.getSeverityScore());
        marker.setLocationAccuracy(request.getLocationAccuracy());
        marker.setCaptureSource(request.getCaptureSource());
        marker.setLatitude(request.getLocation().getLatitude());
        marker.setLongitude(request.getLocation().getLongitude());
        marker.setNumberOfPeople(request.getNumberOfPeople());
        marker.setEmergencyType(request.getEmergencyType());
        marker.setAssistanceType(request.getAssistanceType());
        return marker;
    }

    private ZoneMapMarkerDTO toZoneMarker(DisasterZone zone) {
        ZoneRisk calculated = calculated(zone);
        Optional<ZoneRiskEvent> latest = zoneRiskEventRepository
                .findFirstByDisasterZone_IdOrderByCreatedAtDescIdDesc(zone.getId());
        ZoneMapMarkerDTO marker = new ZoneMapMarkerDTO();
        marker.setId(zone.getId());
        marker.setZoneName(zone.getZoneName());
        marker.setDisasterEventId(zone.getDisasterEvent().getId());
        marker.setLatitude(zone.getLocation().getLatitude());
        marker.setLongitude(zone.getLocation().getLongitude());
        marker.setBoundaryGeoJson(zone.getBoundaryGeoJson());
        marker.setCalculatedRiskLevel(calculated.level());
        marker.setEffectiveRiskLevel(latest.map(ZoneRiskEvent::getNewLevel).orElse(calculated.level()));
        marker.setRiskOverridden(latest.map(event -> event.getSource() == ZoneRiskSource.MANUAL).orElse(false));
        return marker;
    }

    private DisasterMapMarkerDTO toDisasterMarker(DisasterEvent event) {
        DisasterMapMarkerDTO marker = new DisasterMapMarkerDTO();
        marker.setId(event.getId());
        marker.setDisasterType(event.getDisasterType());
        marker.setStatus(event.getStatus());
        marker.setSeverity(event.getSeverity());
        marker.setLatitude(event.getLocation().getLatitude());
        marker.setLongitude(event.getLocation().getLongitude());
        return marker;
    }

    private ShelterMapMarkerDTO toShelterMarker(Shelter shelter) {
        ShelterMapMarkerDTO marker = new ShelterMapMarkerDTO();
        marker.setId(shelter.getId());
        marker.setLatitude(shelter.getLocation().getLatitude());
        marker.setLongitude(shelter.getLocation().getLongitude());
        marker.setDistrict(shelter.getLocation().getDistrict());
        marker.setProvince(shelter.getLocation().getProvince());
        marker.setStatus(shelter.getStatus());
        marker.setCapacity(shelter.getCapacity());
        marker.setCurrentOccupancy(shelter.getCurrentOccupancy());
        marker.setAvailableBeds(beds(shelter));
        return marker;
    }

    private InventoryMapMarkerDTO toInventoryMarker(Inventory inventory) {
        int reserved = inventory.getQuantityReserved() == null ? 0 : inventory.getQuantityReserved();
        int available = Math.max(0, inventory.getQuantityAvailable() - reserved);
        InventoryMapMarkerDTO marker = new InventoryMapMarkerDTO();
        marker.setId(inventory.getId());
        marker.setLatitude(inventory.getLocation().getLatitude());
        marker.setLongitude(inventory.getLocation().getLongitude());
        marker.setDistrict(inventory.getLocation().getDistrict());
        marker.setProvince(inventory.getLocation().getProvince());
        marker.setResourceName(inventory.getResource().getName());
        marker.setResourceType(inventory.getResource().getType());
        marker.setAvailableQuantity(available);
        return marker;
    }

    private WeatherMapMarkerDTO toWeatherMarker(WeatherData weather) {
        WeatherMapMarkerDTO marker = new WeatherMapMarkerDTO();
        marker.setId(weather.getId());
        marker.setTemperature(weather.getTemperature());
        marker.setRainfall(weather.getRainfall());
        marker.setWindSpeed(weather.getWindSpeed());
        marker.setHumidity(weather.getHumidity());
        marker.setRecordedAt(weather.getRecordedAt());
        marker.setLatitude(weather.getLocation().getLatitude());
        marker.setLongitude(weather.getLocation().getLongitude());
        return marker;
    }

    private LocationMapMarkerDTO toLocationMarker(GeoLocation location) {
        LocationMapMarkerDTO marker = new LocationMapMarkerDTO();
        marker.setId(location.getId());
        marker.setLatitude(location.getLatitude());
        marker.setLongitude(location.getLongitude());
        marker.setAddress(location.getAddress());
        marker.setDistrict(location.getDistrict());
        marker.setProvince(location.getProvince());
        marker.setReferenceCount(
                disasterEventRepository.countByLocation_Id(location.getId())
                        + disasterZoneRepository.countByLocation_Id(location.getId())
                        + shelterRepository.countByLocation_Id(location.getId())
                        + victimRequestRepository.countByLocation_Id(location.getId())
                        + weatherDataRepository.countByLocation_Id(location.getId())
                        + inventoryRepository.countByLocation_Id(location.getId())
        );
        return marker;
    }

    private ZoneRisk calculated(DisasterZone zone) {
        return severityScoringService.assessZone(
                zone.getDisasterEvent().getSeverity(),
                zone.getDisasterEvent().getDisasterType(),
                zone.getAffectedPopulation(),
                zone.getVulnerabilityLevel()
        );
    }

    private RiskAssessment effective(DisasterZone zone) {
        ZoneRisk calculated = calculated(zone);
        return zoneRiskEventRepository.findFirstByDisasterZone_IdOrderByCreatedAtDescIdDesc(zone.getId())
                .map(event -> new RiskAssessment(event.getNewLevel(), event.getSource() == ZoneRiskSource.MANUAL))
                .orElseGet(() -> new RiskAssessment(calculated.level(), false));
    }

    private UUID sharedHousehold(UUID requestId) {
        List<RequestPerson> links = requestPersonRepository.findByVictimRequest_Id(requestId);
        if (links.isEmpty()) {
            return null;
        }
        UUID shared = null;
        for (RequestPerson link : links) {
            List<HouseholdMember> open = householdMemberRepository.findByPerson_IdAndLeftAtIsNull(link.getPerson().getId());
            if (open.size() != 1) {
                return null;
            }
            UUID householdId = open.get(0).getHousehold().getId();
            if (shared == null) {
                shared = householdId;
            } else if (!shared.equals(householdId)) {
                return null;
            }
        }
        return shared;
    }

    private static boolean within(GeoQuery query, GeoLocation location) {
        return GeoMath.distanceKm(query.latitude(), query.longitude(), location.getLatitude(), location.getLongitude())
                <= query.radiusKm();
    }

    private static int beds(Shelter shelter) {
        return shelter.getCapacity() - shelter.getCurrentOccupancy();
    }

    private static RequestStatus parseRequestStatus(String status) {
        return parse(status, RequestStatus.class, "Status is not valid");
    }

    private static DisasterStatus parseDisasterStatus(String status) {
        return parse(status, DisasterStatus.class, "Status is not valid");
    }

    private static ShelterStatus parseShelterStatus(String status) {
        return parse(status, ShelterStatus.class, "Status is not valid");
    }

    private static RiskLevel parseRisk(String riskLevel) {
        return parse(riskLevel, RiskLevel.class, "Risk level is not valid");
    }

    private static <E extends Enum<E>> E parse(String value, Class<E> type, String message) {
        if (value == null) {
            return null;
        }
        try {
            return Enum.valueOf(type, value);
        } catch (IllegalArgumentException exception) {
            throw new CustomException(message);
        }
    }

    private record RiskAssessment(RiskLevel level, boolean overridden) {
    }
}
