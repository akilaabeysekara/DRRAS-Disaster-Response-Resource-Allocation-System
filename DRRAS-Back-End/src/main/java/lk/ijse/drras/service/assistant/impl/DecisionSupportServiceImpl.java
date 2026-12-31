package lk.ijse.drras.service.assistant.impl;

import lk.ijse.drras.dto.disaster.AlertDTO;
import lk.ijse.drras.dto.assistant.AllocationAdviceDTO;
import lk.ijse.drras.dto.assistant.AllocationCandidateDTO;
import lk.ijse.drras.dto.assistant.AssistantAnswerDTO;
import lk.ijse.drras.dto.assistant.DecisionFactorDTO;
import lk.ijse.drras.dto.disaster.DisasterEventDTO;
import lk.ijse.drras.dto.assistant.PriorityRecommendationDTO;
import lk.ijse.drras.dto.assistant.PublicGuidanceDTO;
import lk.ijse.drras.dto.shelter.PublicShelterDTO;
import lk.ijse.drras.dto.assistant.RiskAssessmentDTO;
import lk.ijse.drras.dto.shelter.ShelterDTO;
import lk.ijse.drras.dto.assistant.ShortageGroupDTO;
import lk.ijse.drras.dto.assistant.ShortageReportDTO;
import lk.ijse.drras.dto.victim.VictimRequestDTO;
import lk.ijse.drras.dto.disaster.ZoneRisk;
import lk.ijse.drras.entity.disaster.DisasterEvent;
import lk.ijse.drras.entity.disaster.DisasterZone;
import lk.ijse.drras.entity.geo.GeoLocation;
import lk.ijse.drras.entity.inventory.Inventory;
import lk.ijse.drras.entity.Resource;
import lk.ijse.drras.entity.shelter.Shelter;
import lk.ijse.drras.entity.WeatherData;
import lk.ijse.drras.entity.disaster.ZoneRiskEvent;
import lk.ijse.drras.enums.victim.AssistanceType;
import lk.ijse.drras.enums.disaster.DisasterStatus;
import lk.ijse.drras.enums.victim.PriorityLevel;
import lk.ijse.drras.enums.ResourceType;
import lk.ijse.drras.enums.disaster.RiskLevel;
import lk.ijse.drras.enums.disaster.ZoneRiskSource;
import lk.ijse.drras.exception.CustomException;
import lk.ijse.drras.exception.ResourceNotFoundException;
import lk.ijse.drras.repository.disaster.DisasterEventRepository;
import lk.ijse.drras.repository.disaster.DisasterZoneRepository;
import lk.ijse.drras.repository.inventory.InventoryRepository;
import lk.ijse.drras.repository.shelter.ShelterRepository;
import lk.ijse.drras.repository.WeatherDataRepository;
import lk.ijse.drras.repository.disaster.ZoneRiskEventRepository;
import lk.ijse.drras.security.StaffAccess;
import lk.ijse.drras.service.disaster.AlertService;
import lk.ijse.drras.service.assistant.DecisionSupportService;
import lk.ijse.drras.service.disaster.DisasterEventService;
import lk.ijse.drras.service.disaster.SeverityScoringService;
import lk.ijse.drras.service.shelter.ShelterService;
import lk.ijse.drras.service.victim.VictimRequestService;
import lk.ijse.drras.service.geo.GeoMath;
import lk.ijse.drras.util.PageResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DecisionSupportServiceImpl implements DecisionSupportService {

    static final String UNIT_MISMATCH =
            "Open requests are counted in people. Inventory is counted in stock units. "
                    + "These units are not comparable, so no shortage was calculated by subtracting one from the other.";

    private static final String UNSPECIFIED = "Unspecified";
    private static final String KIND_INVENTORY = "INVENTORY";
    private static final String KIND_SHELTER = "SHELTER";
    private static final int DEFAULT_PRIORITY_LIMIT = 50;
    private static final int MAX_PRIORITY_LIMIT = 100;
    private static final int MAX_CANDIDATES = 5;
    private static final int MAX_GROUPS = 100;
    private static final int MAX_EVIDENCE = 8;
    private static final double DEFAULT_RADIUS_KM = 50.0;

    private static final List<DisasterStatus> ACTIVE_DISASTERS = List.of(
            DisasterStatus.ACTIVE,
            DisasterStatus.CONTAINED
    );
    private static final Set<DisasterStatus> PUBLIC_EVENT_STATUSES = EnumSet.of(
            DisasterStatus.UNVERIFIED,
            DisasterStatus.ACTIVE,
            DisasterStatus.CONTAINED,
            DisasterStatus.RESOLVED
    );
    private static final int PUBLIC_RECORD_LIMIT = 40;
    private static final int PUBLIC_ALERT_LIMIT = 10;

    /**
     * Planning hints only. A person is not a stock unit, and one request may point at several types.
     * Shelter demand is handled as beds, not as {@link ResourceType#SHELTER_SUPPLIES}.
     */
    private static final Map<AssistanceType, Set<ResourceType>> PLANNING_HINTS = Map.of(
            AssistanceType.MEDICAL, EnumSet.of(ResourceType.MEDICINE_KIT, ResourceType.FIRST_AID_KIT),
            AssistanceType.BASIC_NEEDS, EnumSet.of(
                    ResourceType.FOOD,
                    ResourceType.WATER,
                    ResourceType.HYGIENE_KIT,
                    ResourceType.BLANKETS,
                    ResourceType.CLOTHES,
                    ResourceType.EMERGENCY_KIT
            )
    );

    /** Same keys as {@code VictimRequestServiceImpl} open-request ordering. Rank comes from {@link PriorityLevel}. */
    private static final Comparator<VictimRequestDTO> OPEN_REQUEST_ORDER = Comparator
            .comparingInt(DecisionSupportServiceImpl::urgencyRank)
            .thenComparing(VictimRequestDTO::getCreatedAt, Comparator.nullsLast(Comparator.naturalOrder()))
            .thenComparing(VictimRequestDTO::getId, Comparator.nullsLast(Comparator.naturalOrder()));

    private final DisasterEventRepository disasterEventRepository;
    private final DisasterZoneRepository disasterZoneRepository;
    private final ZoneRiskEventRepository zoneRiskEventRepository;
    private final WeatherDataRepository weatherDataRepository;
    private final InventoryRepository inventoryRepository;
    private final ShelterRepository shelterRepository;
    private final SeverityScoringService severityScoringService;
    private final VictimRequestService victimRequestService;
    private final DisasterEventService disasterEventService;
    private final ShelterService shelterService;
    private final AlertService alertService;

    @Override
    public List<RiskAssessmentDTO> risks(String disasterEventId, String minimumLevel) {
        UUID disasterId = optionalUuid(disasterEventId, "disasterEventId");
        if (disasterId != null && !disasterEventRepository.existsById(disasterId)) {
            throw new ResourceNotFoundException("Disaster event not found");
        }
        RiskLevel minimum = minimumLevel(minimumLevel);
        List<DisasterZone> zones = disasterId == null
                ? list(disasterZoneRepository.findByDisasterEvent_StatusIn(ACTIVE_DISASTERS))
                : list(disasterZoneRepository.findMapCandidates(null, disasterId, null, null, null, null, null, null));

        Map<String, Optional<WeatherData>> weatherByDistrict = new HashMap<>();
        Map<UUID, ZoneRiskEvent> latestByZone = latestRiskEvents(zones);
        List<RiskAssessmentDTO> assessments = new ArrayList<>();
        for (DisasterZone zone : zones) {
            RiskAssessmentDTO assessment = assess(zone, weatherByDistrict, latestByZone.get(zone.getId()));
            if (rank(assessment.getEffectiveLevel()) >= rank(minimum)) {
                assessments.add(assessment);
            }
        }
        assessments.sort(Comparator
                .comparingInt((RiskAssessmentDTO item) -> rank(item.getEffectiveLevel())).reversed()
                .thenComparing(RiskAssessmentDTO::getCalculatedScore, Comparator.nullsLast(Comparator.reverseOrder()))
                .thenComparing(RiskAssessmentDTO::getZoneName, Comparator.nullsLast(String::compareToIgnoreCase))
                .thenComparing(item -> item.getZoneId() == null ? "" : item.getZoneId().toString()));
        return assessments;
    }

    @Override
    public List<PriorityRecommendationDTO> priorities(String disasterEventId, Integer limit) {
        UUID disasterId = existingDisaster(disasterEventId);
        int capped = limit(limit);
        return openRequests(disasterId).stream()
                .sorted(OPEN_REQUEST_ORDER)
                .limit(capped)
                .map(this::toPriority)
                .toList();
    }

    @Override
    public ShortageReportDTO shortages(String disasterEventId, Integer threshold) {
        if (threshold != null && threshold < 0) {
            throw new CustomException("Threshold cannot be negative");
        }
        UUID disasterId = existingDisaster(disasterEventId);
        Map<GroupKey, StockBucket> stock = stockByTypeAndDistrict();
        Map<GroupKey, DemandBucket> demand = new LinkedHashMap<>();
        int shelterRequests = 0;
        int unmappedRequests = 0;
        for (VictimRequestDTO request : openRequests(disasterId)) {
            AssistanceType assistance = request.getAssistanceType();
            if (assistance == AssistanceType.SHELTER) {
                shelterRequests++;
                continue;
            }
            Set<ResourceType> types = assistance == null ? null : PLANNING_HINTS.get(assistance);
            if (types == null) {
                unmappedRequests++;
                continue;
            }
            String district = district(request.getDistrict());
            int people = request.getNumberOfPeople() == null ? 0 : request.getNumberOfPeople();
            for (ResourceType type : types) {
                DemandBucket bucket = demand.computeIfAbsent(new GroupKey(type, district), key -> new DemandBucket());
                bucket.requests++;
                bucket.people += people;
                addEvidence(bucket.evidence, request.getId());
            }
        }

        Set<GroupKey> keys = new LinkedHashSet<>();
        keys.addAll(stock.keySet());
        keys.addAll(demand.keySet());
        List<ShortageGroupDTO> groups = new ArrayList<>();
        for (GroupKey key : keys) {
            StockBucket stored = stock.getOrDefault(key, new StockBucket());
            DemandBucket asked = demand.getOrDefault(key, new DemandBucket());
            int free = stored.onHand - stored.reserved;
            if (!includeGroup(free, asked.people, threshold)) {
                continue;
            }
            groups.add(toShortage(key, stored, asked, free));
        }
        groups.sort(Comparator
                .comparingInt(ShortageGroupDTO::getPeopleAsking).reversed()
                .thenComparingInt(ShortageGroupDTO::getFreeQuantity)
                .thenComparing(group -> group.getResourceType().name())
                .thenComparing(ShortageGroupDTO::getDistrict, Comparator.nullsLast(String::compareToIgnoreCase)));

        List<String> limitations = new ArrayList<>();
        limitations.add(UNIT_MISMATCH);
        limitations.add("A request that maps to several resource types is counted once under each type. People are not split across those types.");
        limitations.add("No stock was reserved, allocated, or transferred.");
        if (shelterRequests > 0) {
            limitations.add(shelterRequests + " open request(s) ask for shelter. Shelter demand is a count of people who need beds and is not compared with inventory units.");
        }
        if (unmappedRequests > 0) {
            limitations.add(unmappedRequests + " open request(s) ask for evacuation, rescue, transport, or other assistance. No inventory comparison was made for them.");
        }
        if (groups.size() > MAX_GROUPS) {
            groups = new ArrayList<>(groups.subList(0, MAX_GROUPS));
            limitations.add("Only the first 100 groups are shown.");
        }
        return new ShortageReportDTO(groups, limitations);
    }

    @Override
    public AllocationAdviceDTO allocations(String victimRequestId, Double radiusKm) {
        UUID requestId = requiredUuid(victimRequestId, "victimRequestId");
        double radius = radius(radiusKm);
        VictimRequestDTO request = victimRequestService.getVictimRequestById(requestId);
        AllocationAdviceDTO advice = new AllocationAdviceDTO();
        advice.setVictimRequestId(requestId);
        advice.getLimitations().add("No inventory was reserved or allocated, and no rescue mission was created.");

        if (request.getStatus() == null || !request.getStatus().isOpen()) {
            advice.getLimitations().add("This victim request is closed. No allocation was suggested, and the request was not changed.");
            return advice;
        }

        boolean pin = request.getLocationAccuracy() != null
                && request.getLocationAccuracy().needsPoint()
                && request.getLatitude() != null
                && request.getLongitude() != null;
        if (!pin) {
            advice.getLimitations().add("The victim request has no exact or approximate location, so distance cannot be calculated. No candidate was invented.");
            return advice;
        }

        int people = request.getNumberOfPeople() == null ? 0 : request.getNumberOfPeople();
        AssistanceType assistance = request.getAssistanceType();
        if (assistance == AssistanceType.SHELTER) {
            if (people < 1) {
                advice.getLimitations().add("Number of people is missing, so shelter fit was not checked.");
                return advice;
            }
            advice.setCandidates(shelterCandidates(request, radius, people));
            advice.getLimitations().add("Only open shelters with enough free beds for the number of people were considered. Free beds and people are both counts of people. No check-in was created.");
            if (advice.getCandidates().isEmpty()) {
                advice.getLimitations().add("No open shelter within the radius has enough free beds.");
            }
            return advice;
        }

        Set<ResourceType> types = assistance == null ? null : PLANNING_HINTS.get(assistance);
        if (types == null) {
            advice.getLimitations().add("This assistance type has no inventory or shelter mapping. No candidate was suggested.");
            return advice;
        }
        advice.setCandidates(inventoryCandidates(request, radius, people, types));
        advice.getLimitations().add("Inventory with no free quantity was excluded.");
        advice.getLimitations().add("Suggested quantities use the people count only as a planning ceiling. Stock units and people are not the same unit.");
        if (advice.getCandidates().isEmpty()) {
            advice.getLimitations().add("No mapped stock with a free quantity was found within the radius.");
        }
        return advice;
    }

    @Override
    public AssistantAnswerDTO assist(String message) {
        AssistantQuestion question = AssistantQuestion.parse(message);
        String conversational = AIChatServiceImpl.conversationalReply(question);
        if (conversational != null) {
            return conversationalAnswer(conversational);
        }
        if (!StaffAccess.isStaff() || !question.asksOperationalSupport()) {
            return fromPublic(publicGuidance(message));
        }
        List<RiskAssessmentDTO> riskRows = risks(null, null);
        List<PriorityRecommendationDTO> priorityRows = priorities(null, MAX_PRIORITY_LIMIT);
        ShortageReportDTO shortageReport = shortages(null, null);
        return staffAnswer(riskRows, priorityRows, shortageReport, message);
    }

    @Override
    public PublicGuidanceDTO publicGuidance(String message) {
        AssistantQuestion question = AssistantQuestion.parse(message);
        String conversational = AIChatServiceImpl.conversationalReply(question);
        if (conversational != null) {
            return new PublicGuidanceDTO(conversational, "", conversational, List.of(), true);
        }
        return PublicAssistantAnswers.compose(
                question,
                risks(null, null),
                question.includeEvents() ? loadEventFacts() : List.of(),
                question.includeShelters() ? loadShelterFacts(question) : List.of(),
                question.includeAlerts() ? loadAlertFacts() : List.of()
        );
    }

    private Map<UUID, ZoneRiskEvent> latestRiskEvents(List<DisasterZone> zones) {
        List<UUID> zoneIds = zones.stream()
                .map(DisasterZone::getId)
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        if (zoneIds.isEmpty()) {
            return Map.of();
        }
        Map<UUID, ZoneRiskEvent> latest = new HashMap<>();
        for (ZoneRiskEvent event : list(zoneRiskEventRepository.findByDisasterZone_IdIn(zoneIds))) {
            if (event == null || event.getDisasterZone() == null || event.getDisasterZone().getId() == null) {
                continue;
            }
            UUID zoneId = event.getDisasterZone().getId();
            ZoneRiskEvent current = latest.get(zoneId);
            if (current == null || newerThan(event, current)) {
                latest.put(zoneId, event);
            }
        }
        return latest;
    }

    private static boolean newerThan(ZoneRiskEvent candidate, ZoneRiskEvent current) {
        int byTime = compareNullable(candidate.getCreatedAt(), current.getCreatedAt());
        if (byTime != 0) {
            return byTime > 0;
        }
        return compareNullable(candidate.getId(), current.getId()) > 0;
    }

    private static <T extends Comparable<? super T>> int compareNullable(T left, T right) {
        if (left == null || right == null) {
            if (left == null && right == null) {
                return 0;
            }
            return left == null ? -1 : 1;
        }
        return left.compareTo(right);
    }

    private RiskAssessmentDTO assess(
            DisasterZone zone,
            Map<String, Optional<WeatherData>> weatherByDistrict,
            ZoneRiskEvent latestEvent
    ) {
        DisasterEvent event = zone.getDisasterEvent();
        ZoneRisk calculated = severityScoringService.assessZone(
                event == null ? null : event.getSeverity(),
                event == null ? null : event.getDisasterType(),
                zone.getAffectedPopulation(),
                zone.getVulnerabilityLevel()
        );
        Optional<ZoneRiskEvent> latest = Optional.ofNullable(latestEvent);
        RiskLevel effective = latest.map(ZoneRiskEvent::getNewLevel).orElse(calculated.level());
        boolean overridden = latest.map(item -> item.getSource() == ZoneRiskSource.MANUAL).orElse(false);

        RiskAssessmentDTO dto = new RiskAssessmentDTO();
        dto.setZoneId(zone.getId());
        dto.setZoneName(zone.getZoneName());
        dto.setDisasterEventId(event == null ? null : event.getId());
        dto.setDistrict(district(zone.getLocation()));
        dto.setDisasterTypeName(event == null || event.getDisasterType() == null ? null : event.getDisasterType().name());
        dto.setDisasterStatusName(event == null || event.getStatus() == null ? null : event.getStatus().name());
        dto.setDisasterStartTime(event == null ? null : event.getStartTime());
        dto.setZoneUpdatedAt(zone.getUpdatedAt());
        dto.setCalculatedScore(calculated.score());
        dto.setCalculatedLevel(calculated.level());
        dto.setEffectiveLevel(effective);
        dto.setRiskOverridden(overridden);
        if (overridden) {
            dto.setOverrideReason(latest.map(ZoneRiskEvent::getReason).orElse(null));
        }

        dto.getReasons().add(factor(
                "disaster severity",
                event == null || event.getSeverity() == null ? "missing" : event.getSeverity().name(),
                "Existing zone formula weight 0.35"));
        dto.getReasons().add(factor(
                "disaster type",
                event == null || event.getDisasterType() == null ? "missing" : event.getDisasterType().name(),
                event == null || event.getDisasterType() == null
                        ? "Existing hazard weight unavailable"
                        : "Existing hazard weight " + severityScoringService.disasterTypeWeight(event.getDisasterType())));
        dto.getReasons().add(factor(
                "affected population",
                zone.getAffectedPopulation() == null ? "missing" : zone.getAffectedPopulation().toString(),
                "Existing zone formula weight 0.25"));
        dto.getReasons().add(factor(
                "vulnerability",
                zone.getVulnerabilityLevel() == null ? "missing" : zone.getVulnerabilityLevel().name(),
                "Existing zone formula weight 0.20"));
        dto.getReasons().add(factor(
                "calculated score",
                calculated.score() == null ? "unassessed" : calculated.score().toString(),
                "Produced by the existing SeverityScoringService.assessZone method"));
        dto.getReasons().add(factor(
                "effective level",
                effective == null ? "missing" : effective.name(),
                overridden
                        ? "Latest zone risk event is a manual override. The calculated level is unchanged."
                        : "Latest zone risk event when one exists; otherwise the calculated level."));

        addEvidence(dto.getEvidenceIds(), zone.getId() == null ? null : zone.getId().toString());
        if (event != null && event.getId() != null) {
            addEvidence(dto.getEvidenceIds(), event.getId().toString());
        }
        latest.map(ZoneRiskEvent::getId).ifPresent(id -> addEvidence(dto.getEvidenceIds(), id.toString()));

        if (calculated.level() == RiskLevel.UNASSESSED) {
            dto.getLimitations().add("Calculated risk is unassessed because severity, disaster type, affected population, or vulnerability is missing. No substitute score was invented.");
        }
        if (overridden) {
            dto.getLimitations().add("The effective level comes from the latest manual override. The calculated level is unchanged.");
        }
        dto.getLimitations().add("This assessment does not change the zone, its history, or any victim request.");

        if (UNSPECIFIED.equals(dto.getDistrict())) {
            dto.getLimitations().add("No district is stored for this zone, so weather was not assumed.");
        } else {
            WeatherData weather = weatherByDistrict
                    .computeIfAbsent(dto.getDistrict(), this::latestWeather)
                    .orElse(null);
            if (weather == null) {
                dto.getLimitations().add("No weather observation is stored for this district. Weather was not assumed.");
            } else {
                dto.setWeatherNote(weatherNote(weather));
                addEvidence(dto.getEvidenceIds(), weather.getId() == null ? null : weather.getId().toString());
                dto.getLimitations().add("Weather is context only and is not an input to the calculated score.");
            }
        }
        return dto;
    }

    private PriorityRecommendationDTO toPriority(VictimRequestDTO request) {
        PriorityRecommendationDTO dto = new PriorityRecommendationDTO();
        dto.setVictimRequestId(parseStoredId(request.getId()));
        dto.setPriorityLevel(request.getPriorityLevel());
        dto.setSeverityScore(request.getSeverityScore());
        dto.setCondition(request.getCondition());
        dto.setNumberOfPeople(request.getNumberOfPeople());
        dto.setEmergencyType(request.getEmergencyType());
        dto.setAssistanceType(request.getAssistanceType());
        dto.setLocationAccuracy(request.getLocationAccuracy());
        dto.setDistrict(district(request.getDistrict()));
        dto.getReasons().add(factor(
                "stored priority",
                request.getPriorityLevel() == null ? "missing" : request.getPriorityLevel().name(),
                "Open requests are ordered by this urgency, then creation time, then id"));
        dto.getReasons().add(factor(
                "stored severity score",
                request.getSeverityScore() == null ? "missing" : request.getSeverityScore().toString(),
                "Recorded when the request was saved by the existing severity scorer"));
        dto.getReasons().add(factor(
                "condition",
                request.getCondition() == null ? "missing" : request.getCondition().name(),
                "Input already used by the stored severity score"));
        dto.getReasons().add(factor(
                "number of people",
                request.getNumberOfPeople() == null ? "missing" : request.getNumberOfPeople().toString(),
                "Input already used by the stored severity score"));
        dto.getReasons().add(factor(
                "emergency type",
                request.getEmergencyType() == null ? "missing" : request.getEmergencyType().name(),
                request.getEmergencyType() == null
                        ? "Existing disaster-type weight unavailable"
                        : "Existing disaster-type weight " + severityScoringService.disasterTypeWeight(request.getEmergencyType())));
        addEvidence(dto.getEvidenceIds(), request.getId());
        if (request.getSeverityScore() == null) {
            dto.getLimitations().add("The stored severity score is missing. The shown priority is the stored priority, not a new calculation.");
        }
        if (request.getLocationAccuracy() == null || !request.getLocationAccuracy().needsPoint()) {
            dto.getLimitations().add("Location is not an exact or approximate pin.");
        }
        dto.getLimitations().add("This recommendation does not change the request priority or status.");
        return dto;
    }

    private ShortageGroupDTO toShortage(GroupKey key, StockBucket stored, DemandBucket asked, int free) {
        ShortageGroupDTO dto = new ShortageGroupDTO();
        dto.setResourceType(key.type());
        dto.setDistrict(key.district());
        dto.setOnHandQuantity(stored.onHand);
        dto.setReservedQuantity(stored.reserved);
        dto.setFreeQuantity(free);
        dto.setOpenRequestCount(asked.requests);
        dto.setPeopleAsking(asked.people);
        dto.setComparison(UNIT_MISMATCH);
        dto.getEvidenceIds().addAll(stored.evidence);
        for (String evidence : asked.evidence) {
            addEvidence(dto.getEvidenceIds(), evidence);
        }
        dto.getLimitations().add(UNIT_MISMATCH);
        if (free < 0) {
            dto.getLimitations().add("Reserved quantity exceeds on-hand quantity.");
        }
        if (asked.requests == 0) {
            dto.getLimitations().add("No assistance type maps to this resource type, so people were not counted against it.");
        }
        return dto;
    }

    private List<AllocationCandidateDTO> shelterCandidates(VictimRequestDTO request, double radiusKm, int people) {
        if (people < 1) {
            return List.of();
        }
        GeoMath.Box box = GeoMath.around(request.getLatitude(), request.getLongitude(), radiusKm);
        List<Shelter> shelters = list(shelterRepository.findAvailableInBox(
                null,
                null,
                people,
                box.minLatitude(),
                box.maxLatitude(),
                box.minLongitude(),
                box.maxLongitude()
        ));
        List<AllocationCandidateDTO> candidates = new ArrayList<>();
        for (Shelter shelter : shelters) {
            if (shelter.getLocation() == null
                    || shelter.getLocation().getLatitude() == null
                    || shelter.getLocation().getLongitude() == null) {
                continue;
            }
            double distance = GeoMath.distanceKm(
                    request.getLatitude(),
                    request.getLongitude(),
                    shelter.getLocation().getLatitude(),
                    shelter.getLocation().getLongitude());
            if (distance > radiusKm) {
                continue;
            }
            int beds = beds(shelter);
            if (beds < people) {
                continue;
            }
            AllocationCandidateDTO candidate = new AllocationCandidateDTO();
            candidate.setKind(KIND_SHELTER);
            candidate.setTargetId(shelter.getId());
            candidate.setLabel(shelter.getName());
            candidate.setDistanceKm(round2(distance));
            candidate.setFreeBeds(beds);
            candidate.getReasons().add(factor("distance", candidate.getDistanceKm() + " km", "Sorted before free beds"));
            candidate.getReasons().add(factor("free beds", Integer.toString(beds), "Capacity minus current occupancy, from the existing shelter record"));
            candidate.getReasons().add(factor("people", Integer.toString(people), "Free beds and people use the same unit"));
            addEvidence(candidate.getEvidenceIds(), request.getId());
            addEvidence(candidate.getEvidenceIds(), shelter.getId() == null ? null : shelter.getId().toString());
            candidate.getLimitations().add("No check-in or rescue mission was created.");
            candidates.add(candidate);
        }
        return rank(candidates, true);
    }

    private List<AllocationCandidateDTO> inventoryCandidates(
            VictimRequestDTO request,
            double radiusKm,
            int people,
            Set<ResourceType> types
    ) {
        GeoMath.Box box = GeoMath.around(request.getLatitude(), request.getLongitude(), radiusKm);
        List<Inventory> rows = list(inventoryRepository.findLocatedCandidates(
                null,
                null,
                box.minLatitude(),
                box.maxLatitude(),
                box.minLongitude(),
                box.maxLongitude()
        ));
        List<AllocationCandidateDTO> candidates = new ArrayList<>();
        for (Inventory item : rows) {
            Resource resource = item.getResource();
            if (resource == null || resource.getType() == null || !types.contains(resource.getType())) {
                continue;
            }
            if (item.getLocation() == null
                    || item.getLocation().getLatitude() == null
                    || item.getLocation().getLongitude() == null) {
                continue;
            }
            int free = freeQuantity(item);
            if (free <= 0) {
                continue;
            }
            double distance = GeoMath.distanceKm(
                    request.getLatitude(),
                    request.getLongitude(),
                    item.getLocation().getLatitude(),
                    item.getLocation().getLongitude());
            if (distance > radiusKm) {
                continue;
            }
            AllocationCandidateDTO candidate = new AllocationCandidateDTO();
            candidate.setKind(KIND_INVENTORY);
            candidate.setTargetId(item.getId());
            candidate.setLabel(label(resource));
            candidate.setDistanceKm(round2(distance));
            candidate.setFreeQuantity(free);
            if (people > 0) {
                candidate.setSuggestedQuantity(Math.min(free, people));
            }
            candidate.getReasons().add(factor("distance", candidate.getDistanceKm() + " km", "Sorted before free quantity"));
            candidate.getReasons().add(factor("free quantity", Integer.toString(free), "On-hand quantity minus reserved quantity"));
            candidate.getReasons().add(factor("resource type", resource.getType().name(), "Planning hint for the requested assistance"));
            candidate.getReasons().add(factor("unit comparison", "unsupported", UNIT_MISMATCH));
            addEvidence(candidate.getEvidenceIds(), request.getId());
            addEvidence(candidate.getEvidenceIds(), item.getId() == null ? null : item.getId().toString());
            candidate.getLimitations().add(UNIT_MISMATCH);
            candidate.getLimitations().add("No reservation was created.");
            candidates.add(candidate);
        }
        return rank(candidates, false);
    }

    private List<PublicAssistantAnswers.EventFact> loadEventFacts() {
        List<PublicAssistantAnswers.EventFact> facts = new ArrayList<>();
        int pageNumber = 0;
        while (facts.size() < PUBLIC_RECORD_LIMIT) {
            PageResponse<DisasterEventDTO> page = disasterEventService.pageDisasterEvents(PageRequest.of(
                    pageNumber, PUBLIC_RECORD_LIMIT, Sort.by(Sort.Order.desc("startTime"), Sort.Order.asc("id"))));
            List<DisasterEventDTO> content = page == null ? List.of() : list(page.getContent());
            if (content.isEmpty()) {
                break;
            }
            for (DisasterEventDTO event : content) {
                if (event == null || !PUBLIC_EVENT_STATUSES.contains(event.getStatus())) {
                    continue;
                }
                facts.add(new PublicAssistantAnswers.EventFact(
                        event.getDisasterType() == null ? null : event.getDisasterType().name(),
                        event.getStatus().name(),
                        district(event.getDistrict()),
                        clip(redactDigits(event.getDescription())),
                        event.getStartTime(),
                        event.getUpdatedAt()
                ));
                if (facts.size() == PUBLIC_RECORD_LIMIT) {
                    break;
                }
            }
            if (page == null || page.isLast() || content.size() < PUBLIC_RECORD_LIMIT) {
                break;
            }
            pageNumber++;
        }
        return facts;
    }

    private List<PublicAssistantAnswers.ShelterFact> loadShelterFacts(AssistantQuestion question) {
        String district = question.districts.size() == 1 ? question.districts.iterator().next() : null;
        List<ShelterDTO> rows = new ArrayList<>(list(shelterService.getAllShelters()));
        rows.removeIf(Objects::isNull);
        rows.sort(Comparator
                .comparing((ShelterDTO shelter) -> shelter.getName() == null ? "" : shelter.getName(), String.CASE_INSENSITIVE_ORDER)
                .thenComparing(shelter -> shelter.getId() == null ? "" : shelter.getId()));
        List<PublicAssistantAnswers.ShelterFact> facts = new ArrayList<>();
        for (ShelterDTO shelter : rows) {
            if (facts.size() == PUBLIC_RECORD_LIMIT) {
                break;
            }
            if (shelter == null || (district != null && !district.equals(district(shelter.getDistrict())))) {
                continue;
            }
            PublicShelterDTO visible = PublicShelterDTO.from(shelter);
            facts.add(new PublicAssistantAnswers.ShelterFact(
                    visible.getName(),
                    district(shelter.getDistrict()),
                    visible.getStatus() == null ? null : visible.getStatus().name(),
                    visible.getCapacity() == null ? 0 : visible.getCapacity(),
                    visible.getCurrentOccupancy() == null ? 0 : visible.getCurrentOccupancy(),
                    visible.getAvailableCapacity() == null ? 0 : visible.getAvailableCapacity(),
                    visible.getUpdatedAt()
            ));
        }
        return facts;
    }

    private List<PublicAssistantAnswers.AlertFact> loadAlertFacts() {
        PageResponse<AlertDTO> page = alertService.pageActiveAlerts(
                PageRequest.of(0, PUBLIC_ALERT_LIMIT, Sort.by(Sort.Order.desc("createdAt"))));
        Map<String, String> districtByEvent = new HashMap<>();
        List<PublicAssistantAnswers.AlertFact> facts = new ArrayList<>();
        for (AlertDTO alert : page == null ? List.<AlertDTO>of() : list(page.getContent())) {
            if (alert == null) {
                continue;
            }
            facts.add(new PublicAssistantAnswers.AlertFact(
                    clip(redactDigits(alert.getTitle())),
                    alert.getSeverity() == null ? null : alert.getSeverity().name(),
                    clip(redactDigits(alert.getMessage())),
                    districtByEvent.computeIfAbsent(alert.getDisasterEventId(), this::districtOfEvent),
                    alert.getUpdatedAt()
            ));
        }
        return facts;
    }

    private String districtOfEvent(String eventId) {
        if (eventId == null || eventId.isBlank()) {
            return UNSPECIFIED;
        }
        try {
            DisasterEventDTO event = disasterEventService.getDisasterEventById(UUID.fromString(eventId));
            return district(event == null ? null : event.getDistrict());
        } catch (IllegalArgumentException | ResourceNotFoundException exception) {
            return UNSPECIFIED;
        }
    }

    private static AssistantAnswerDTO conversationalAnswer(String reply) {
        AssistantAnswerDTO answer = new AssistantAnswerDTO();
        answer.setAnswer(reply);
        answer.setDataUsed(List.of());
        answer.setInsufficientData(true);
        answer.setNarratedByModel(false);
        return answer;
    }

    private static AssistantAnswerDTO fromPublic(PublicGuidanceDTO guidance) {
        AssistantAnswerDTO answer = new AssistantAnswerDTO();
        if (guidance == null) {
            answer.setAnswer("Recorded decision-support data is not available. Nothing was allocated.");
            answer.setInsufficientData(true);
            answer.setNarratedByModel(false);
            return answer;
        }
        answer.setAnswer(guidance.getRecordedAnswer());
        answer.setDataUsed(new ArrayList<>(guidance.getDataUsed()));
        answer.setInsufficientData(guidance.isInsufficientData());
        answer.setNarratedByModel(false);
        return answer;
    }

    private static String redactDigits(String value) {
        if (value == null) {
            return "";
        }
        return value.replaceAll("(?<!\\d)\\+?[0-9]{10}(?!\\d)", "[redacted]");
    }

    private static String clip(String value) {
        if (value == null) {
            return "";
        }
        String cleaned = value.replace('\n', ' ').replace('\r', ' ').trim();
        if (cleaned.length() <= 160) {
            return cleaned;
        }
        return cleaned.substring(0, 157) + "...";
    }

    private AssistantAnswerDTO staffAnswer(
            List<RiskAssessmentDTO> riskRows,
            List<PriorityRecommendationDTO> priorityRows,
            ShortageReportDTO shortageReport,
            String message
    ) {
        StringBuilder text = new StringBuilder();
        text.append("Advisory only. No victim request, priority, inventory, reservation, allocation, or rescue mission was changed. ");
        text.append("The question was not used as a source of operational facts.\n");
        if (message == null || message.isBlank()) {
            text.append("No question was provided.\n");
        }
        text.append("\nRecorded risk areas:\n");
        if (riskRows.isEmpty()) {
            text.append("None recorded.\n");
        } else {
            for (RiskAssessmentDTO risk : riskRows.stream().limit(MAX_CANDIDATES).toList()) {
                text.append("- ")
                        .append(text(risk.getZoneName()))
                        .append(", ")
                        .append(text(risk.getDistrict()))
                        .append(": calculated ")
                        .append(risk.getCalculatedLevel())
                        .append(", effective ")
                        .append(risk.getEffectiveLevel());
                if (risk.isRiskOverridden()) {
                    text.append(" (manual override");
                    if (risk.getOverrideReason() != null && !risk.getOverrideReason().isBlank()) {
                        text.append(": ").append(risk.getOverrideReason().trim());
                    }
                    text.append(')');
                }
                text.append('\n');
            }
        }
        text.append("\nOpen requests in the existing priority order:\n");
        if (priorityRows.isEmpty()) {
            text.append("None.\n");
        } else {
            for (PriorityRecommendationDTO priority : priorityRows.stream().limit(MAX_CANDIDATES).toList()) {
                text.append("- ")
                        .append(priority.getVictimRequestId())
                        .append(' ')
                        .append(priority.getPriorityLevel())
                        .append(", ")
                        .append(priority.getCondition())
                        .append(", ")
                        .append(priority.getNumberOfPeople())
                        .append(" people, ")
                        .append(priority.getAssistanceType())
                        .append('\n');
            }
            if (priorityRows.size() > MAX_CANDIDATES) {
                text.append("Showing ")
                        .append(MAX_CANDIDATES)
                        .append(" of ")
                        .append(priorityRows.size())
                        .append(".\n");
            }
        }
        text.append("\nStock planning hints:\n");
        text.append(UNIT_MISMATCH).append('\n');
        List<ShortageGroupDTO> groups = shortageReport.getGroups() == null ? List.of() : shortageReport.getGroups();
        if (groups.isEmpty()) {
            text.append("No stock or mapped demand group met the shortage view.\n");
        } else {
            for (ShortageGroupDTO group : groups.stream().limit(MAX_CANDIDATES).toList()) {
                text.append("- ")
                        .append(group.getResourceType())
                        .append(" in ")
                        .append(group.getDistrict())
                        .append(": free ")
                        .append(group.getFreeQuantity())
                        .append(" stock units, reserved ")
                        .append(group.getReservedQuantity())
                        .append(", people asking ")
                        .append(group.getPeopleAsking())
                        .append('\n');
            }
        }
        if (shortageReport.getLimitations() != null) {
            for (String limitation : shortageReport.getLimitations()) {
                if (!UNIT_MISMATCH.equals(limitation)) {
                    text.append(limitation).append('\n');
                }
            }
        }
        text.append("Allocation suggestions are produced only for one open victim request and are not run from this question.\n");

        boolean empty = riskRows.isEmpty() && priorityRows.isEmpty() && groups.isEmpty();
        AssistantAnswerDTO answer = new AssistantAnswerDTO();
        answer.setAnswer(text.toString().trim());
        answer.setDataUsed(List.of("risks", "priorities", "shortages"));
        answer.setInsufficientData(empty);
        answer.setNarratedByModel(false);
        return answer;
    }

    private Map<GroupKey, StockBucket> stockByTypeAndDistrict() {
        Map<GroupKey, StockBucket> stock = new LinkedHashMap<>();
        for (Inventory item : list(inventoryRepository.findAll())) {
            Resource resource = item.getResource();
            if (resource == null || resource.getType() == null) {
                continue;
            }
            StockBucket bucket = stock.computeIfAbsent(
                    new GroupKey(resource.getType(), district(item.getLocation())),
                    key -> new StockBucket());
            bucket.onHand += item.getQuantityAvailable() == null ? 0 : item.getQuantityAvailable();
            bucket.reserved += item.getQuantityReserved() == null ? 0 : item.getQuantityReserved();
            addEvidence(bucket.evidence, item.getId() == null ? null : item.getId().toString());
        }
        return stock;
    }

    private List<VictimRequestDTO> openRequests(UUID disasterId) {
        List<VictimRequestDTO> loaded = victimRequestService.getOpenVictimRequestsByPriority();
        String disaster = disasterId == null ? null : disasterId.toString();
        return list(loaded).stream()
                .filter(request -> request.getStatus() != null && request.getStatus().isOpen())
                .filter(request -> disaster == null || disaster.equals(request.getDisasterEventId()))
                .toList();
    }

    private List<AllocationCandidateDTO> rank(List<AllocationCandidateDTO> candidates, boolean beds) {
        candidates.sort(Comparator
                .comparing(AllocationCandidateDTO::getDistanceKm, Comparator.nullsLast(Comparator.naturalOrder()))
                .thenComparing(
                        candidate -> beds ? candidate.getFreeBeds() : candidate.getFreeQuantity(),
                        Comparator.nullsLast(Comparator.reverseOrder()))
                .thenComparing(candidate -> candidate.getTargetId() == null ? "" : candidate.getTargetId().toString()));
        if (candidates.size() <= MAX_CANDIDATES) {
            return candidates;
        }
        return new ArrayList<>(candidates.subList(0, MAX_CANDIDATES));
    }

    private Optional<WeatherData> latestWeather(String district) {
        List<WeatherData> observations = list(weatherDataRepository.findLocatedCandidates(
                district, null, null, null, null, null));
        return observations.stream().findFirst();
    }

    private static String weatherNote(WeatherData weather) {
        String rainfall = weather.getRainfall() == null ? "not recorded" : weather.getRainfall().toString();
        return "Weather observation " + weather.getId()
                + " recorded " + weather.getRecordedAt()
                + ", rainfall " + rainfall
                + ". This observation is context only and is not an input to the calculated score.";
    }

    private UUID existingDisaster(String raw) {
        UUID disasterId = optionalUuid(raw, "disasterEventId");
        if (disasterId != null && !disasterEventRepository.existsById(disasterId)) {
            throw new ResourceNotFoundException("Disaster event not found");
        }
        return disasterId;
    }

    private static boolean includeGroup(int free, int people, Integer threshold) {
        if (threshold == null) {
            return free <= 0 || people > 0;
        }
        return free <= threshold;
    }

    private static int freeQuantity(Inventory item) {
        int reserved = item.getQuantityReserved() == null ? 0 : item.getQuantityReserved();
        int onHand = item.getQuantityAvailable() == null ? 0 : item.getQuantityAvailable();
        return onHand - reserved;
    }

    private static int beds(Shelter shelter) {
        int capacity = shelter.getCapacity() == null ? 0 : shelter.getCapacity();
        int occupied = shelter.getCurrentOccupancy() == null ? 0 : shelter.getCurrentOccupancy();
        return capacity - occupied;
    }

    private static String label(Resource resource) {
        String name = resource.getName() == null || resource.getName().isBlank()
                ? resource.getType().name()
                : resource.getName().trim();
        if (resource.getUnit() == null || resource.getUnit().isBlank()) {
            return name;
        }
        return name + " (" + resource.getUnit().trim() + ")";
    }

    private static String district(GeoLocation location) {
        if (location == null || location.getDistrict() == null || location.getDistrict().isBlank()) {
            return UNSPECIFIED;
        }
        return location.getDistrict().trim();
    }

    private static String district(String district) {
        if (district == null || district.isBlank()) {
            return UNSPECIFIED;
        }
        return district.trim();
    }

    private static DecisionFactorDTO factor(String factor, String value, String basis) {
        return new DecisionFactorDTO(factor, value, basis);
    }

    private static void addEvidence(List<String> evidence, String value) {
        if (value == null || value.isBlank() || evidence.size() >= MAX_EVIDENCE || evidence.contains(value)) {
            return;
        }
        evidence.add(value);
    }

    private static int urgencyRank(VictimRequestDTO request) {
        PriorityLevel level = request.getPriorityLevel();
        return level == null ? Integer.MAX_VALUE : level.urgencyRank();
    }

    private static int rank(RiskLevel level) {
        if (level == null) {
            return 0;
        }
        return switch (level) {
            case UNASSESSED -> 0;
            case LOW -> 1;
            case MEDIUM -> 2;
            case HIGH -> 3;
            case CRITICAL -> 4;
        };
    }

    private static RiskLevel minimumLevel(String raw) {
        if (raw == null || raw.isBlank()) {
            return RiskLevel.UNASSESSED;
        }
        try {
            return RiskLevel.valueOf(raw.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException exception) {
            throw new CustomException("minimumLevel must be UNASSESSED, LOW, MEDIUM, HIGH, or CRITICAL");
        }
    }

    private static int limit(Integer limit) {
        int value = limit == null ? DEFAULT_PRIORITY_LIMIT : limit;
        if (value < 1 || value > MAX_PRIORITY_LIMIT) {
            throw new CustomException("Limit must be between 1 and 100");
        }
        return value;
    }

    private static double radius(Double radiusKm) {
        double value = radiusKm == null ? DEFAULT_RADIUS_KM : radiusKm;
        if (value <= 0 || value > DEFAULT_RADIUS_KM) {
            throw new CustomException("Radius must be greater than 0 and at most 50 kilometres");
        }
        return value;
    }

    private static UUID optionalUuid(String raw, String name) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        return parseUuid(raw, name);
    }

    private static UUID requiredUuid(String raw, String name) {
        if (raw == null || raw.isBlank()) {
            throw new CustomException(name + " is required");
        }
        return parseUuid(raw, name);
    }

    private static UUID parseUuid(String raw, String name) {
        try {
            return UUID.fromString(raw.trim());
        } catch (IllegalArgumentException exception) {
            throw new CustomException(name + " must be a UUID");
        }
    }

    private static UUID parseStoredId(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        try {
            return UUID.fromString(raw.trim());
        } catch (IllegalArgumentException exception) {
            return null;
        }
    }

    private static double round2(double value) {
        return BigDecimal.valueOf(value).setScale(2, RoundingMode.HALF_UP).doubleValue();
    }

    private static String text(String value) {
        return value == null || value.isBlank() ? UNSPECIFIED : value.trim();
    }

    private static <T> List<T> list(List<T> values) {
        return values == null ? List.of() : values;
    }

    private record GroupKey(ResourceType type, String district) {
    }

    private static final class StockBucket {
        private int onHand;
        private int reserved;
        private final List<String> evidence = new ArrayList<>();
    }

    private static final class DemandBucket {
        private int requests;
        private int people;
        private final List<String> evidence = new ArrayList<>();
    }
}
