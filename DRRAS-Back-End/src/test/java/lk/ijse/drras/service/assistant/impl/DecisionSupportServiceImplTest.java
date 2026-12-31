package lk.ijse.drras.service.assistant.impl;
import lk.ijse.drras.service.assistant.impl.DecisionSupportServiceImpl;
import lk.ijse.drras.service.disaster.impl.SeverityScoringServiceImpl;


import com.fasterxml.jackson.databind.ObjectMapper;
import lk.ijse.drras.dto.disaster.AlertDTO;
import lk.ijse.drras.dto.assistant.AllocationAdviceDTO;
import lk.ijse.drras.dto.disaster.DisasterEventDTO;
import lk.ijse.drras.dto.shelter.ShelterDTO;
import lk.ijse.drras.dto.assistant.PriorityRecommendationDTO;
import lk.ijse.drras.dto.assistant.RiskAssessmentDTO;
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
import lk.ijse.drras.enums.disaster.AlertSeverity;
import lk.ijse.drras.enums.victim.AssistanceType;
import lk.ijse.drras.enums.disaster.DisasterSeverity;
import lk.ijse.drras.enums.disaster.DisasterStatus;
import lk.ijse.drras.enums.disaster.EmergencyType;
import lk.ijse.drras.enums.geo.LocationAccuracy;
import lk.ijse.drras.enums.victim.PriorityLevel;
import lk.ijse.drras.enums.victim.RequestStatus;
import lk.ijse.drras.enums.ResourceType;
import lk.ijse.drras.enums.disaster.RiskLevel;
import lk.ijse.drras.enums.shelter.ShelterStatus;
import lk.ijse.drras.enums.victim.VictimCondition;
import lk.ijse.drras.enums.disaster.VulnerabilityLevel;
import lk.ijse.drras.enums.disaster.ZoneRiskSource;
import lk.ijse.drras.exception.CustomException;
import lk.ijse.drras.exception.ResourceNotFoundException;
import lk.ijse.drras.repository.disaster.DisasterEventRepository;
import lk.ijse.drras.repository.disaster.DisasterZoneRepository;
import lk.ijse.drras.repository.inventory.InventoryRepository;
import lk.ijse.drras.repository.rescue.RescueMissionRepository;
import lk.ijse.drras.repository.shelter.ShelterRepository;
import lk.ijse.drras.repository.WeatherDataRepository;
import lk.ijse.drras.repository.disaster.ZoneRiskEventRepository;
import lk.ijse.drras.service.disaster.AlertService;
import lk.ijse.drras.service.disaster.DisasterEventService;
import lk.ijse.drras.service.inventory.InventoryStockService;
import lk.ijse.drras.service.rescue.RescueMissionService;
import lk.ijse.drras.service.disaster.SeverityScoringService;
import lk.ijse.drras.service.shelter.ShelterService;
import lk.ijse.drras.service.victim.VictimRequestService;
import lk.ijse.drras.util.PageResponse;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.nullable;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DecisionSupportServiceImplTest {

    private static final ObjectMapper JSON = new ObjectMapper();
    private static final String CONTACT_NAME = "Nimal Perera";
    private static final String CONTACT_PHONE = "0771234567";
    private static final String OVERRIDE_REASON = "OVERRIDE-SECRET";

    @Mock private DisasterEventRepository disasterEventRepository;
    @Mock private DisasterZoneRepository disasterZoneRepository;
    @Mock private ZoneRiskEventRepository zoneRiskEventRepository;
    @Mock private WeatherDataRepository weatherDataRepository;
    @Mock private InventoryRepository inventoryRepository;
    @Mock private ShelterRepository shelterRepository;
    @Mock private VictimRequestService victimRequestService;
    @Mock private DisasterEventService disasterEventService;
    @Mock private ShelterService shelterService;
    @Mock private AlertService alertService;

    private final SeverityScoringService scoring = new SeverityScoringServiceImpl();
    private DecisionSupportServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new DecisionSupportServiceImpl(
                disasterEventRepository,
                disasterZoneRepository,
                zoneRiskEventRepository,
                weatherDataRepository,
                inventoryRepository,
                shelterRepository,
                scoring,
                victimRequestService,
                disasterEventService,
                shelterService,
                alertService
        );
    }

    @AfterEach
    void clearSecurity() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void serviceDoesNotDependOnStockOrRescueWriters() {
        assertThat(Arrays.stream(DecisionSupportServiceImpl.class.getDeclaredFields())
                .map(field -> field.getType().getName()))
                .doesNotContain(
                        RescueMissionRepository.class.getName(),
                        RescueMissionService.class.getName(),
                        InventoryStockService.class.getName()
                );
    }

    @Test
    void riskUsesTheExistingScoreAndSeparatesAManualOverride() throws Exception {
        DisasterZone calculated = zone(
                "Low plain",
                DisasterSeverity.LOW,
                EmergencyType.OTHER,
                10,
                VulnerabilityLevel.LOW
        );
        DisasterZone overridden = zone(
                "Kelani flood plain",
                null,
                null,
                null,
                null
        );
        overridden.getLocation().setDistrict("Colombo");
        ZoneRiskEvent event = new ZoneRiskEvent();
        event.setId(UUID.randomUUID());
        event.setSource(ZoneRiskSource.MANUAL);
        event.setNewLevel(RiskLevel.CRITICAL);
        event.setReason(OVERRIDE_REASON);
        WeatherData weather = new WeatherData();
        weather.setId(UUID.randomUUID());
        weather.setRainfall(12.5);
        weather.setRecordedAt(LocalDateTime.of(2026, 12, 1, 8, 0));
        weather.setLocation(overridden.getLocation());

        event.setDisasterZone(overridden);
        when(disasterZoneRepository.findByDisasterEvent_StatusIn(any())).thenReturn(List.of(calculated, overridden));
        when(zoneRiskEventRepository.findByDisasterZone_IdIn(any())).thenReturn(List.of(event));
        when(weatherDataRepository.findLocatedCandidates(
                nullable(String.class), nullable(String.class),
                nullable(Double.class), nullable(Double.class),
                nullable(Double.class), nullable(Double.class)
        )).thenReturn(List.of(weather));

        List<RiskAssessmentDTO> risks = service.risks(null, null);

        ZoneRisk expectedLow = scoring.assessZone(
                DisasterSeverity.LOW, EmergencyType.OTHER, 10, VulnerabilityLevel.LOW);
        assertThat(risks).extracting(RiskAssessmentDTO::getZoneName)
                .containsExactly("Kelani flood plain", "Low plain");
        assertThat(service.risks(null, "HIGH")).extracting(RiskAssessmentDTO::getZoneName)
                .containsExactly("Kelani flood plain");
        RiskAssessmentDTO manual = risks.get(0);
        assertThat(manual.isRiskOverridden()).isTrue();
        assertThat(manual.getEffectiveLevel()).isEqualTo(RiskLevel.CRITICAL);
        assertThat(manual.getCalculatedLevel()).isEqualTo(RiskLevel.UNASSESSED);
        assertThat(manual.getCalculatedScore()).isNull();
        assertThat(manual.getOverrideReason()).isEqualTo(OVERRIDE_REASON);
        assertThat(manual.getWeatherNote()).contains("context only").doesNotContain("6.9271");
        assertThat(manual.getLimitations()).anyMatch(item -> item.contains("not an input"));
        assertThat(manual.getReasons()).extracting(factor -> factor.getFactor()).contains("calculated score");

        List<RiskAssessmentDTO> includingLow = service.risks(null, "LOW");
        RiskAssessmentDTO low = includingLow.stream()
                .filter(item -> "Low plain".equals(item.getZoneName()))
                .findFirst()
                .orElseThrow();
        assertThat(low.getCalculatedScore()).isEqualTo(expectedLow.score());
        assertThat(low.getCalculatedLevel()).isEqualTo(expectedLow.level());
        assertThat(low.getEffectiveLevel()).isEqualTo(expectedLow.level());
        assertThat(low.isRiskOverridden()).isFalse();
        assertThat(JSON.writeValueAsString(low)).doesNotContain("actorId", "contactNumber");

        assertThat(calculated.getZoneName()).isEqualTo("Low plain");
        assertThat(event.getNewLevel()).isEqualTo(RiskLevel.CRITICAL);
        verify(zoneRiskEventRepository, never()).save(any());
        verify(disasterZoneRepository, never()).save(any());
        verifyNoInteractions(victimRequestService);
    }

    @Test
    void unknownDisasterIsNotFound() {
        UUID missing = UUID.randomUUID();
        when(disasterEventRepository.existsById(missing)).thenReturn(false);

        assertThatThrownBy(() -> service.risks(missing.toString(), null))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(disasterZoneRepository, never()).findByDisasterEvent_StatusIn(any());
    }

    @Test
    void prioritiesFollowStoredUrgencyAndOmitContactFields() throws Exception {
        VictimRequestDTO low = request(PriorityLevel.LOW, LocalDateTime.of(2026, 1, 1, 0, 0));
        VictimRequestDTO critical = request(PriorityLevel.CRITICAL, LocalDateTime.of(2026, 6, 1, 0, 0));
        critical.setSeverityScore(90.0);
        critical.setCondition(VictimCondition.CRITICAL);
        VictimRequestDTO closed = request(PriorityLevel.CRITICAL, LocalDateTime.of(2026, 1, 2, 0, 0));
        closed.setStatus(RequestStatus.COMPLETED);
        when(victimRequestService.getOpenVictimRequestsByPriority()).thenReturn(List.of(low, closed, critical));

        List<PriorityRecommendationDTO> ordered = service.priorities(null, null);

        assertThat(ordered).extracting(PriorityRecommendationDTO::getVictimRequestId)
                .containsExactly(UUID.fromString(critical.getId()), UUID.fromString(low.getId()));
        assertThat(ordered.get(0).getReasons()).extracting(factor -> factor.getFactor())
                .contains("stored priority", "stored severity score", "condition");
        assertThat(ordered.get(0).getLimitations())
                .anyMatch(item -> item.contains("does not change the request priority"));
        String json = JSON.writeValueAsString(ordered);
        assertThat(json).doesNotContain(CONTACT_NAME, CONTACT_PHONE, "secret description", "6.9271");
        verify(victimRequestService, never()).updateVictimRequest(any(), any());
    }

    @Test
    void shortagesKeepPeopleAndStockUnitsApart() {
        Inventory kits = inventory(ResourceType.MEDICINE_KIT, "Medicine kits", 10, 4, "Colombo", 6.93, 79.86);
        VictimRequestDTO medical = request(PriorityLevel.HIGH, LocalDateTime.of(2026, 5, 1, 0, 0));
        medical.setAssistanceType(AssistanceType.MEDICAL);
        medical.setNumberOfPeople(3);
        medical.setDistrict("Colombo");
        VictimRequestDTO rescue = request(PriorityLevel.HIGH, LocalDateTime.of(2026, 5, 2, 0, 0));
        rescue.setAssistanceType(AssistanceType.RESCUE);
        VictimRequestDTO shelter = request(PriorityLevel.HIGH, LocalDateTime.of(2026, 5, 3, 0, 0));
        shelter.setAssistanceType(AssistanceType.SHELTER);
        when(victimRequestService.getOpenVictimRequestsByPriority()).thenReturn(List.of(medical, rescue, shelter));
        when(inventoryRepository.findAll()).thenReturn(List.of(kits));

        ShortageReportDTO report = service.shortages(null, null);

        ShortageGroupDTO medicine = report.getGroups().stream()
                .filter(group -> group.getResourceType() == ResourceType.MEDICINE_KIT)
                .findFirst()
                .orElseThrow();
        ShortageGroupDTO firstAid = report.getGroups().stream()
                .filter(group -> group.getResourceType() == ResourceType.FIRST_AID_KIT)
                .findFirst()
                .orElseThrow();
        assertThat(medicine.getFreeQuantity()).isEqualTo(6);
        assertThat(medicine.getReservedQuantity()).isEqualTo(4);
        assertThat(medicine.getPeopleAsking()).isEqualTo(3);
        assertThat(medicine.getComparison()).isEqualTo(DecisionSupportServiceImpl.UNIT_MISMATCH);
        assertThat(firstAid.getFreeQuantity()).isZero();
        assertThat(firstAid.getPeopleAsking()).isEqualTo(3);
        assertThat(report.getLimitations()).anyMatch(item -> item.contains("ask for shelter"));
        assertThat(report.getLimitations()).anyMatch(item -> item.contains("No inventory comparison"));
        assertThat(kits.getQuantityAvailable()).isEqualTo(10);
        assertThat(kits.getQuantityReserved()).isEqualTo(4);
        verify(inventoryRepository, never()).save(any());
    }

    @Test
    void allocationsRankFreeStockByDistanceAndDoNotReserveIt() throws Exception {
        VictimRequestDTO request = locatedRequest(AssistanceType.MEDICAL, RequestStatus.PENDING, 2);
        Inventory near = inventory(ResourceType.MEDICINE_KIT, "Near kits", 8, 0, "Colombo", 6.9271, 79.8612);
        Inventory far = inventory(ResourceType.MEDICINE_KIT, "Far kits", 20, 0, "Colombo", 7.10, 79.8612);
        Inventory empty = inventory(ResourceType.MEDICINE_KIT, "Empty kits", 0, 0, "Colombo", 6.9271, 79.8612);
        when(victimRequestService.getVictimRequestById(UUID.fromString(request.getId()))).thenReturn(request);
        when(inventoryRepository.findLocatedCandidates(
                nullable(String.class), nullable(String.class),
                nullable(Double.class), nullable(Double.class),
                nullable(Double.class), nullable(Double.class)
        )).thenReturn(List.of(far, empty, near));

        AllocationAdviceDTO advice = service.allocations(request.getId(), null);

        assertThat(advice.getCandidates()).extracting(candidate -> candidate.getTargetId())
                .containsExactly(near.getId(), far.getId());
        assertThat(advice.getCandidates().get(0).getFreeQuantity()).isEqualTo(8);
        assertThat(advice.getCandidates().get(0).getSuggestedQuantity()).isEqualTo(2);
        assertThat(advice.getCandidates().get(0).getDistanceKm()).isEqualTo(0.0);
        assertThat(advice.getLimitations()).anyMatch(item -> item.contains("not the same unit"));
        assertThat(advice.getLimitations()).anyMatch(item -> item.contains("No inventory was reserved"));
        String json = JSON.writeValueAsString(advice);
        assertThat(json).doesNotContain(CONTACT_NAME, CONTACT_PHONE, "6.9271");
        assertThat(near.getQuantityAvailable()).isEqualTo(8);
        verify(inventoryRepository, never()).save(any());
        verify(shelterRepository, never()).save(any());
        verifyNoInteractions(shelterRepository);
    }

    @Test
    void shelterAllocationsRequireEnoughBedsAndCreateNoCheckIn() throws Exception {
        VictimRequestDTO request = locatedRequest(AssistanceType.SHELTER, RequestStatus.ASSIGNED, 4);
        Shelter near = shelter("School hall", 10, 0, 6.9271, 79.8612);
        Shelter far = shelter("Temple hall", 20, 0, 7.10, 79.8612);
        Shelter outside = shelter("Distant hall", 30, 0, 9.0, 80.0);
        when(victimRequestService.getVictimRequestById(UUID.fromString(request.getId()))).thenReturn(request);
        when(shelterRepository.findAvailableInBox(
                nullable(String.class), nullable(String.class), anyInt(),
                anyDouble(), anyDouble(), anyDouble(), anyDouble()
        )).thenReturn(List.of(outside, far, near));

        AllocationAdviceDTO advice = service.allocations(request.getId(), 50.0);

        assertThat(advice.getCandidates()).extracting(candidate -> candidate.getLabel())
                .containsExactly("School hall", "Temple hall");
        assertThat(advice.getCandidates().get(0).getKind()).isEqualTo("SHELTER");
        assertThat(advice.getCandidates().get(0).getFreeBeds()).isEqualTo(10);
        assertThat(JSON.writeValueAsString(advice)).doesNotContain("0771111111", CONTACT_PHONE);
        assertThat(near.getCurrentOccupancy()).isZero();
        verify(shelterRepository, never()).save(any());
        verifyNoInteractions(inventoryRepository);
    }

    @Test
    void closedRequestAndInvalidRadiusDoNotSuggestOrSave() {
        VictimRequestDTO closed = locatedRequest(AssistanceType.MEDICAL, RequestStatus.COMPLETED, 2);
        when(victimRequestService.getVictimRequestById(UUID.fromString(closed.getId()))).thenReturn(closed);

        AllocationAdviceDTO advice = service.allocations(closed.getId(), null);

        assertThat(advice.getCandidates()).isEmpty();
        assertThat(advice.getLimitations()).anyMatch(item -> item.contains("closed"));
        verifyNoInteractions(inventoryRepository, shelterRepository);

        assertThatThrownBy(() -> service.allocations(UUID.randomUUID().toString(), 80.0))
                .isInstanceOf(CustomException.class)
                .hasMessageContaining("50");
    }

    @Test
    void assistantHidesOperationalDetailFromThePublicAndStaysGroundedForStaff() throws Exception {
        DisasterZone zone = zone("Kelani flood plain", null, null, null, null);
        zone.getLocation().setDistrict("Colombo");
        ZoneRiskEvent event = new ZoneRiskEvent();
        event.setId(UUID.randomUUID());
        event.setSource(ZoneRiskSource.MANUAL);
        event.setNewLevel(RiskLevel.CRITICAL);
        event.setReason(OVERRIDE_REASON);
        VictimRequestDTO request = request(PriorityLevel.CRITICAL, LocalDateTime.of(2026, 5, 1, 0, 0));
        Inventory kits = inventory(ResourceType.MEDICINE_KIT, "Medicine kits", 10, 4, "Colombo", 6.93, 79.86);
        event.setDisasterZone(zone);
        when(disasterZoneRepository.findByDisasterEvent_StatusIn(any())).thenReturn(List.of(zone));
        when(zoneRiskEventRepository.findByDisasterZone_IdIn(any())).thenReturn(List.of(event));
        when(weatherDataRepository.findLocatedCandidates(
                nullable(String.class), nullable(String.class),
                nullable(Double.class), nullable(Double.class),
                nullable(Double.class), nullable(Double.class)
        )).thenReturn(List.of());
        when(victimRequestService.getOpenVictimRequestsByPriority()).thenReturn(List.of(request));
        when(inventoryRepository.findAll()).thenReturn(List.of(kits));

        authenticate("ROLE_PUBLIC");
        var publicAnswer = service.assist("deploy rescue teams to " + CONTACT_PHONE);
        assertThat(publicAnswer.isNarratedByModel()).isFalse();
        assertThat(publicAnswer.getDataUsed()).containsExactly("risks");
        assertThat(JSON.writeValueAsString(publicAnswer))
                .contains("Kelani flood plain", "Colombo", "CRITICAL")
                .doesNotContain(
                        OVERRIDE_REASON,
                        CONTACT_NAME,
                        CONTACT_PHONE,
                        request.getId(),
                        zone.getId().toString(),
                        "6.9271",
                        "79.8612",
                        "6.93",
                        "stock units",
                        "reserved",
                        "people",
                        "deploy");
        verifyNoInteractions(victimRequestService);
        verify(inventoryRepository, never()).findAll();

        authenticate("ROLE_OFFICER");
        var staffAnswer = service.assist("deploy rescue teams");
        assertThat(staffAnswer.isNarratedByModel()).isFalse();
        assertThat(staffAnswer.isInsufficientData()).isFalse();
        assertThat(staffAnswer.getDataUsed()).containsExactly("risks", "priorities", "shortages");
        assertThat(staffAnswer.getAnswer())
                .contains(OVERRIDE_REASON, request.getId(), DecisionSupportServiceImpl.UNIT_MISMATCH)
                .doesNotContain(CONTACT_NAME, CONTACT_PHONE);
        assertThat(staffAnswer.getAnswer()).contains("was not used as a source of operational facts");
        verify(inventoryRepository, never()).save(any());
        verify(zoneRiskEventRepository, never()).save(any());
    }

    @Test
    void staffAssistDoesNotDumpOperationalSupportForGreetingsOrRiskQuestions() {
        DisasterZone zone = zone("Kelani flood plain", DisasterSeverity.HIGH, EmergencyType.FLOOD, 20, VulnerabilityLevel.HIGH);
        zone.getLocation().setDistrict("Colombo");
        when(disasterZoneRepository.findByDisasterEvent_StatusIn(any())).thenReturn(List.of(zone));
        when(weatherDataRepository.findLocatedCandidates(
                nullable(String.class), nullable(String.class),
                nullable(Double.class), nullable(Double.class),
                nullable(Double.class), nullable(Double.class)
        )).thenReturn(List.of());

        authenticate("ROLE_OFFICER");
        var greeting = service.assist("Hi");
        var general = service.assist("What is DRRAS?");
        var district = service.assist("What is happening in Colombo?");

        assertThat(greeting.getAnswer()).isEqualTo(AIChatServiceImpl.GREETING_REPLY);
        assertThat(greeting.getDataUsed()).isEmpty();
        assertThat(greeting.getAnswer()).doesNotContain("Recorded risk areas", "calculated", "Advisory only");
        assertThat(general.getAnswer()).isEqualTo(AIChatServiceImpl.GENERAL_REPLY);
        assertThat(general.getDataUsed()).doesNotContain("priorities", "shortages");
        assertThat(general.getAnswer()).doesNotContain("Recorded risk areas", "Kelani flood plain");
        assertThat(district.getAnswer()).contains("Kelani flood plain", "Colombo");
        assertThat(district.getDataUsed()).doesNotContain("priorities", "shortages");
        assertThat(district.getAnswer()).doesNotContain("Recorded risk areas", "Open requests in the existing priority order");
        verifyNoInteractions(victimRequestService);
        verify(inventoryRepository, never()).findAll();
    }

    @Test
    void greetingsAndUnclearMessagesDoNotQueryRecords() {
        var greeting = service.publicGuidance("Hi");
        var thanks = service.publicGuidance("Thank you");
        var help = service.publicGuidance("I need help");

        assertThat(greeting.getRecordedAnswer()).isEqualTo(AIChatServiceImpl.GREETING_REPLY);
        assertThat(thanks.getRecordedAnswer()).isEqualTo(AIChatServiceImpl.ACKNOWLEDGEMENT_REPLY);
        assertThat(help.getRecordedAnswer()).isEqualTo(AIChatServiceImpl.CLARIFY_REPLY);
        assertThat(service.publicGuidance("What is DRRAS?").getRecordedAnswer()).isEqualTo(AIChatServiceImpl.GENERAL_REPLY);
        assertThat(greeting.getFactBrief()).isBlank();
        assertThat(greeting.getRecordedAnswer()).doesNotContain("CLARIFICATION", "DISASTER RISK SUMMARY");
        verifyNoInteractions(
                disasterZoneRepository,
                disasterEventRepository,
                zoneRiskEventRepository,
                weatherDataRepository,
                inventoryRepository,
                shelterRepository,
                victimRequestService,
                disasterEventService,
                shelterService,
                alertService);
    }

    @Test
    void publicGuidanceStaysPublicEvenForAnOfficer() throws Exception {
        DisasterZone zone = zone("Kelani flood plain", DisasterSeverity.HIGH, EmergencyType.FLOOD, 20, VulnerabilityLevel.HIGH);
        zone.getLocation().setDistrict("Colombo");
        VictimRequestDTO request = request(PriorityLevel.CRITICAL, LocalDateTime.of(2026, 5, 1, 0, 0));
        when(disasterZoneRepository.findByDisasterEvent_StatusIn(any())).thenReturn(List.of(zone));
        when(weatherDataRepository.findLocatedCandidates(
                nullable(String.class), nullable(String.class),
                nullable(Double.class), nullable(Double.class),
                nullable(Double.class), nullable(Double.class)
        )).thenReturn(List.of());

        authenticate("ROLE_OFFICER");
        var guidance = service.publicGuidance("What is happening in Colombo?");

        assertThat(guidance.getRecordedAnswer()).contains("Kelani flood plain", "Colombo");
        assertThat(guidance.getRecordedAnswer()).doesNotContain(request.getId(), "stock units", CONTACT_PHONE, "6.9271");
        assertThat(guidance.getFactBrief()).doesNotContain(request.getId(), CONTACT_NAME, CONTACT_PHONE);
        assertThat(guidance.getFallbackExplanation()).isNotEqualTo(guidance.getRecordedAnswer());
        verifyNoInteractions(victimRequestService);
        verify(inventoryRepository, never()).findAll();
    }

    @Test
    void emptyRecordsAreReportedInsteadOfInvented() {
        when(disasterZoneRepository.findByDisasterEvent_StatusIn(any())).thenReturn(List.of());

        var answer = service.assist("where is the flood");

        assertThat(answer.isInsufficientData()).isTrue();
        assertThat(answer.getAnswer()).contains("does not invent");
    }

    @Test
    void latestRiskEventIsLoadedOnceForEveryZone() {
        DisasterZone olderZone = zone("Low plain", DisasterSeverity.LOW, EmergencyType.OTHER, 10, VulnerabilityLevel.LOW);
        DisasterZone newerZone = zone("Kelani flood plain", DisasterSeverity.HIGH, EmergencyType.FLOOD, 20, VulnerabilityLevel.HIGH);
        ZoneRiskEvent older = riskEvent(olderZone, RiskLevel.LOW, LocalDateTime.of(2026, 1, 1, 0, 0));
        ZoneRiskEvent newer = riskEvent(olderZone, RiskLevel.CRITICAL, LocalDateTime.of(2026, 6, 1, 0, 0));
        when(disasterZoneRepository.findByDisasterEvent_StatusIn(any())).thenReturn(List.of(olderZone, newerZone));
        when(zoneRiskEventRepository.findByDisasterZone_IdIn(any())).thenReturn(List.of(older, newer));

        List<RiskAssessmentDTO> risks = service.risks(null, null);

        assertThat(risks).filteredOn(item -> "Low plain".equals(item.getZoneName()))
                .extracting(RiskAssessmentDTO::getEffectiveLevel)
                .containsExactly(RiskLevel.CRITICAL);
        assertThat(risks).filteredOn(item -> "Kelani flood plain".equals(item.getZoneName()))
                .allMatch(item -> !item.isRiskOverridden());
        verify(zoneRiskEventRepository, times(1)).findByDisasterZone_IdIn(any());
        verify(zoneRiskEventRepository, never()).findFirstByDisasterZone_IdOrderByCreatedAtDescIdDesc(any());
    }

    @Test
    void publicGuidanceUsesPublicServicesAndDropsSensitiveFields() {
        DisasterEventDTO visible = new DisasterEventDTO();
        visible.setDisasterType(EmergencyType.FLOOD);
        visible.setStatus(DisasterStatus.RESOLVED);
        visible.setDistrict("Colombo");
        visible.setDescription("Bank is 100% full. Call 0771234567.");
        visible.setLatitude(7.2906);
        visible.setLongitude(80.6337);
        visible.setAddress("12 Secret Lane");
        visible.setLocationId("aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaa1");
        visible.setStartTime(LocalDateTime.of(2026, 5, 2, 8, 0));
        DisasterEventDTO dismissed = new DisasterEventDTO();
        dismissed.setDisasterType(EmergencyType.FIRE);
        dismissed.setStatus(DisasterStatus.DISMISSED);
        dismissed.setDistrict("Colombo");
        dismissed.setDescription("Dismissed warehouse rumour");
        PageResponse<DisasterEventDTO> events = new PageResponse<>();
        events.setContent(List.of(visible, dismissed));
        when(disasterEventService.pageDisasterEvents(any())).thenReturn(events);

        ShelterDTO colombo = new ShelterDTO();
        colombo.setId("shelter-1");
        colombo.setName("Temple hall");
        colombo.setDistrict("Colombo");
        colombo.setStatus(ShelterStatus.OPEN);
        colombo.setCapacity(20);
        colombo.setCurrentOccupancy(4);
        colombo.setAvailableCapacity(16);
        colombo.setContactNumber("0711111111");
        colombo.setFacilities("Helipad");
        colombo.setLatitude(6.9271);
        colombo.setLongitude(79.8612);
        colombo.setAddress("Temple lane");
        ShelterDTO kandy = new ShelterDTO();
        kandy.setName("Kandy hall");
        kandy.setDistrict("Kandy");
        kandy.setStatus(ShelterStatus.OPEN);
        kandy.setCapacity(10);
        kandy.setCurrentOccupancy(1);
        kandy.setAvailableCapacity(9);
        when(shelterService.getAllShelters()).thenReturn(List.of(kandy, colombo));

        String eventId = "bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbb1";
        AlertDTO alert = new AlertDTO();
        alert.setTitle("River warning");
        alert.setSeverity(AlertSeverity.HIGH);
        alert.setMessage("Move away. Phone 0772222222.");
        alert.setDisasterEventId(eventId);
        DisasterEventDTO linked = new DisasterEventDTO();
        linked.setDistrict("Colombo");
        PageResponse<AlertDTO> alerts = new PageResponse<>();
        alerts.setContent(List.of(alert));
        when(alertService.pageActiveAlerts(any())).thenReturn(alerts);
        when(disasterEventService.getDisasterEventById(UUID.fromString(eventId))).thenReturn(linked);

        var guidance = service.publicGuidance("What is happening in Colombo?");

        assertThat(guidance.getRecordedAnswer())
                .contains("Temple hall", "Colombo", "100%", "River warning", "[redacted]")
                .doesNotContain(
                        "0711111111", "0772222222", "Helipad", "Temple lane", "12 Secret Lane",
                        "7.2906", "80.6337", "Dismissed warehouse", "Kandy hall", eventId,
                        "aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaa1");
        assertThat(guidance.getFactBrief())
                .contains("Temple hall", "River warning")
                .doesNotContain("0711111111", "7.2906", "Secret Lane", "Helipad");
        verify(disasterEventService).pageDisasterEvents(any());
        verify(shelterService).getAllShelters();
        verify(alertService).pageActiveAlerts(any());
        verify(disasterEventService, times(1)).getDisasterEventById(any());
        verify(disasterEventRepository, never()).findByStatusIn(any(), any());
        verify(shelterRepository, never()).findMapCandidates(any(), any(), any(), any(), any(), any(), any());
    }

    private void authenticate(String role) {
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(
                "user",
                "n/a",
                List.of(new SimpleGrantedAuthority(role))
        ));
    }

    private ZoneRiskEvent riskEvent(DisasterZone zone, RiskLevel level, LocalDateTime createdAt) {
        ZoneRiskEvent event = new ZoneRiskEvent();
        event.setId(UUID.randomUUID());
        event.setDisasterZone(zone);
        event.setSource(ZoneRiskSource.MANUAL);
        event.setNewLevel(level);
        event.setCreatedAt(createdAt);
        return event;
    }

    private DisasterZone zone(
            String name,
            DisasterSeverity severity,
            EmergencyType type,
            Integer population,
            VulnerabilityLevel vulnerability
    ) {
        GeoLocation location = new GeoLocation();
        location.setId(UUID.randomUUID());
        location.setLatitude(6.9271);
        location.setLongitude(79.8612);
        location.setAddress("Pin");
        location.setDistrict("Galle");
        location.setProvince("Southern");
        DisasterEvent event = new DisasterEvent();
        event.setId(UUID.randomUUID());
        event.setSeverity(severity);
        event.setDisasterType(type);
        event.setStatus(DisasterStatus.ACTIVE);
        event.setLocation(location);
        DisasterZone zone = new DisasterZone();
        zone.setId(UUID.randomUUID());
        zone.setZoneName(name);
        zone.setAffectedPopulation(population);
        zone.setVulnerabilityLevel(vulnerability);
        zone.setDisasterEvent(event);
        zone.setLocation(location);
        return zone;
    }

    private VictimRequestDTO request(PriorityLevel priority, LocalDateTime createdAt) {
        VictimRequestDTO dto = new VictimRequestDTO();
        dto.setId(UUID.randomUUID().toString());
        dto.setStatus(RequestStatus.PENDING);
        dto.setPriorityLevel(priority);
        dto.setCondition(VictimCondition.INJURED);
        dto.setNumberOfPeople(2);
        dto.setEmergencyType(EmergencyType.FLOOD);
        dto.setAssistanceType(AssistanceType.BASIC_NEEDS);
        dto.setLocationAccuracy(LocationAccuracy.DISASTER_AREA);
        dto.setDistrict("Galle");
        dto.setContactName(CONTACT_NAME);
        dto.setContactNumber(CONTACT_PHONE);
        dto.setDescription("secret description");
        dto.setLatitude(6.9271);
        dto.setLongitude(79.8612);
        dto.setCreatedAt(createdAt);
        return dto;
    }

    private VictimRequestDTO locatedRequest(AssistanceType assistance, RequestStatus status, int people) {
        VictimRequestDTO dto = request(PriorityLevel.HIGH, LocalDateTime.of(2026, 5, 1, 0, 0));
        dto.setAssistanceType(assistance);
        dto.setStatus(status);
        dto.setNumberOfPeople(people);
        dto.setLocationAccuracy(LocationAccuracy.EXACT);
        return dto;
    }

    private Inventory inventory(
            ResourceType type,
            String name,
            int available,
            int reserved,
            String district,
            double latitude,
            double longitude
    ) {
        Resource resource = new Resource();
        resource.setId(UUID.randomUUID());
        resource.setName(name);
        resource.setUnit("kits");
        resource.setType(type);
        GeoLocation location = new GeoLocation();
        location.setId(UUID.randomUUID());
        location.setLatitude(latitude);
        location.setLongitude(longitude);
        location.setAddress("Store");
        location.setDistrict(district);
        location.setProvince("Western");
        Inventory inventory = new Inventory();
        inventory.setId(UUID.randomUUID());
        inventory.setResource(resource);
        inventory.setLocation(location);
        inventory.setQuantityAvailable(available);
        inventory.setQuantityReserved(reserved);
        return inventory;
    }

    private Shelter shelter(String name, int capacity, int occupied, double latitude, double longitude) {
        GeoLocation location = new GeoLocation();
        location.setId(UUID.randomUUID());
        location.setLatitude(latitude);
        location.setLongitude(longitude);
        location.setAddress("Hall");
        location.setDistrict("Colombo");
        location.setProvince("Western");
        Shelter shelter = new Shelter();
        shelter.setId(UUID.randomUUID());
        shelter.setName(name);
        shelter.setCapacity(capacity);
        shelter.setCurrentOccupancy(occupied);
        shelter.setContactNumber("0771111111");
        shelter.setStatus(ShelterStatus.OPEN);
        shelter.setLocation(location);
        return shelter;
    }
}
