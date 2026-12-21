package lk.ijse.drras.service.assistant.impl;

import lk.ijse.drras.dto.assistant.PublicGuidanceDTO;
import lk.ijse.drras.dto.assistant.RiskAssessmentDTO;
import lk.ijse.drras.enums.disaster.EmergencyType;
import lk.ijse.drras.enums.disaster.RiskLevel;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.regex.Pattern;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Turns already loaded public records into a recorded answer and a separate explanation.
 * Place names come only from those records.
 */
final class PublicAssistantAnswers {

    static final int LIMIT = 8;

    private static final Set<String> ZONE_STOP = Set.of(
            "flood", "floods", "plain", "area", "road", "zone", "risk", "slope",
            "cutting", "disaster", "prone", "street", "high", "critical", "medium", "low"
    );

    record EventFact(
            String type,
            String status,
            String district,
            String summary,
            LocalDateTime start,
            LocalDateTime updatedAt
    ) {
    }

    record ShelterFact(
            String name,
            String district,
            String status,
            int capacity,
            int occupancy,
            int freeBeds,
            LocalDateTime updatedAt
    ) {
    }

    record AlertFact(
            String title,
            String severity,
            String message,
            String district,
            LocalDateTime updatedAt
    ) {
    }

    private PublicAssistantAnswers() {
    }

    static PublicGuidanceDTO compose(
            AssistantQuestion question,
            List<RiskAssessmentDTO> risks,
            List<EventFact> events,
            List<ShelterFact> shelters,
            List<AlertFact> alerts
    ) {
        AssistantQuestion asked = question == null ? AssistantQuestion.parse(null) : question;
        Selection selection = select(asked, risks, events, shelters, alerts);
        String recorded = recorded(asked, selection);
        String facts = facts(asked, selection);
        String fallback = fallback(asked, selection);
        boolean noRecords = selection.risks.isEmpty()
                && selection.events.isEmpty()
                && selection.shelters.isEmpty()
                && selection.alerts.isEmpty();
        boolean insufficient = conversational(asked)
                || (noRecords
                && asked.kind != AssistantQuestion.Kind.RISK_LEVELS
                && asked.kind != AssistantQuestion.Kind.PRECAUTIONS);
        return new PublicGuidanceDTO(recorded.trim(), facts.trim(), fallback.trim(), selection.sources, insufficient);
    }

    private static Selection select(
            AssistantQuestion question,
            List<RiskAssessmentDTO> risks,
            List<EventFact> events,
            List<ShelterFact> shelters,
            List<AlertFact> alerts
    ) {
        if (conversational(question)) {
            return new Selection(List.of(), List.of(), List.of(), List.of(), List.of(), null);
        }
        List<RiskAssessmentDTO> allRisks = risks == null ? List.of() : risks;
        Set<String> zoneHits = matchedZones(question.normalized, allRisks);
        Set<String> districts = new LinkedHashSet<>(question.districts);
        if (question.kind == AssistantQuestion.Kind.SHELTERS && question.affectedDistricts && districts.isEmpty()) {
            for (RiskAssessmentDTO risk : allRisks) {
                if (rank(risk.getEffectiveLevel()) >= rank(RiskLevel.HIGH) && named(risk.getDistrict())) {
                    districts.add(risk.getDistrict().trim());
                }
            }
        }

        List<RiskAssessmentDTO> chosenRisks = new ArrayList<>();
        for (RiskAssessmentDTO risk : allRisks) {
            if (!placeMatches(risk, districts, zoneHits)) {
                continue;
            }
            if (!question.types.isEmpty() && !question.types.contains(typeOf(risk))) {
                continue;
            }
            if (!question.levels.isEmpty() && !question.highest && !question.levels.contains(risk.getEffectiveLevel())) {
                continue;
            }
            chosenRisks.add(risk);
        }
        if (question.highest) {
            chosenRisks = highestOnly(chosenRisks);
        }

        List<EventFact> chosenEvents = new ArrayList<>();
        if (question.includeEvents()) {
            for (EventFact event : events == null ? List.<EventFact>of() : events) {
                if (!districtMatches(event.district(), districts) || !typeMatches(event.type(), question.types)) {
                    continue;
                }
                chosenEvents.add(event);
                if (chosenEvents.size() >= LIMIT) {
                    break;
                }
            }
        }

        List<ShelterFact> chosenShelters = new ArrayList<>();
        if (question.includeShelters()) {
            for (ShelterFact shelter : shelters == null ? List.<ShelterFact>of() : shelters) {
                if (!districtMatches(shelter.district(), districts)) {
                    continue;
                }
                if (question.openShelters && shelter.status() != null && !"OPEN".equalsIgnoreCase(shelter.status())) {
                    continue;
                }
                chosenShelters.add(shelter);
                if (chosenShelters.size() >= LIMIT) {
                    break;
                }
            }
        }

        List<AlertFact> chosenAlerts = new ArrayList<>();
        if (question.includeAlerts()) {
            for (AlertFact alert : alerts == null ? List.<AlertFact>of() : alerts) {
                if (!districtMatches(alert.district(), districts)) {
                    continue;
                }
                chosenAlerts.add(alert);
                if (chosenAlerts.size() >= LIMIT) {
                    break;
                }
            }
        }

        List<String> sources = new ArrayList<>();
        if (!chosenRisks.isEmpty() && question.kind != AssistantQuestion.Kind.SHELTERS) {
            sources.add("risks");
        }
        if (!chosenEvents.isEmpty()) {
            sources.add("disaster-events");
        }
        if (!chosenShelters.isEmpty()) {
            sources.add("shelters");
        }
        if (!chosenAlerts.isEmpty()) {
            sources.add("alerts");
        }
        return new Selection(chosenRisks, chosenEvents, chosenShelters, chosenAlerts, sources, latest(chosenRisks, chosenEvents, chosenShelters, chosenAlerts));
    }

    private static String recorded(AssistantQuestion question, Selection selection) {
        String conversational = AIChatServiceImpl.conversationalReply(question);
        if (conversational != null) {
            return conversational;
        }
        StringBuilder text = new StringBuilder();
        if (question.operationalRequest || question.kind == AssistantQuestion.Kind.OPERATIONAL) {
            text.append("OPERATIONAL LIMIT\n");
            text.append("This chat cannot assign a rescue, change a record, or show protected operational information. No record was changed.\n\n");
        }
        if (question.kind == AssistantQuestion.Kind.RISK_LEVELS) {
            text.append(classification());
            text.append('\n');
        }
        if (question.kind == AssistantQuestion.Kind.SHELTERS) {
            text.append(shelters(question, selection));
            return text.toString();
        }
        text.append(riskSummary(selection.risks, selection.updatedAt));
        if (!selection.events.isEmpty()) {
            text.append("\n\n").append(events(selection.events));
        }
        if (!selection.shelters.isEmpty()) {
            text.append("\n\n").append(shelterLines(selection.shelters));
        }
        if (!selection.alerts.isEmpty()) {
            text.append("\n\n").append(alertLines(selection.alerts));
        }
        if (question.kind == AssistantQuestion.Kind.PRECAUTIONS) {
            text.append("\n\n").append(preparedness(question.types));
        }
        return text.toString();
    }

    private static String classification() {
        return """
                RISK CLASSIFICATION
                CRITICAL is the highest classification stored on a DRRAS assessment.
                HIGH is the next classification and still calls for attention.
                MEDIUM, LOW, and UNASSESSED are lower stored classifications.
                These labels describe recorded assessments. They are not a new forecast.""";
    }

    private static String riskSummary(List<RiskAssessmentDTO> risks, LocalDateTime updatedAt) {
        StringBuilder text = new StringBuilder();
        text.append("DISASTER RISK SUMMARY\n\n");
        text.append("Overall assessment:\n");
        if (risks.isEmpty()) {
            text.append("No recorded disaster risk matches this question.\n");
            text.append("This answer does not invent an emergency.\n");
        } else {
            text.append(overview(risks)).append('\n');
            for (RiskLevel level : List.of(RiskLevel.CRITICAL, RiskLevel.HIGH, RiskLevel.MEDIUM, RiskLevel.LOW, RiskLevel.UNASSESSED)) {
                List<RiskAssessmentDTO> group = risks.stream()
                        .filter(risk -> risk.getEffectiveLevel() == level)
                        .toList();
                if (group.isEmpty()) {
                    continue;
                }
                text.append('\n').append(level.name()).append(" RISK\n");
                int shown = 0;
                for (RiskAssessmentDTO risk : group) {
                    if (shown == LIMIT) {
                        break;
                    }
                    text.append("- ").append(place(risk.getDistrict())).append(" - ").append(place(risk.getZoneName()));
                    text.append(". Recorded level ").append(level.name()).append('.');
                    if (risk.getDisasterTypeName() != null) {
                        text.append(' ').append(label(risk.getDisasterTypeName())).append('.');
                    }
                    if (risk.getDisasterStatusName() != null) {
                        text.append(" Status ").append(risk.getDisasterStatusName()).append('.');
                        text.append(' ').append(timing(risk.getDisasterStatusName()));
                    }
                    if (risk.getDisasterStartTime() != null) {
                        text.append(" Started ").append(risk.getDisasterStartTime()).append('.');
                    }
                    if (risk.getZoneUpdatedAt() != null) {
                        text.append(" Zone record updated ").append(risk.getZoneUpdatedAt()).append('.');
                    }
                    text.append('\n');
                    shown++;
                }
                if (group.size() > LIMIT) {
                    text.append("Showing ").append(LIMIT).append(" of ").append(group.size()).append(" in this classification.\n");
                }
            }
            text.append("\nInterpretation:\n");
            text.append(interpretation(risks)).append('\n');
        }
        text.append("Data source: DRRAS recorded risk assessments.\n");
        text.append("Data updated: ").append(updatedAt == null ? "unavailable" : updatedAt.toString()).append('.');
        return text.toString();
    }

    private static String shelters(AssistantQuestion question, Selection selection) {
        if (question.affectedDistricts && question.districts.isEmpty() && selection.shelters.isEmpty()) {
            String reason = selection.risks.isEmpty()
                    ? "No district with a HIGH or CRITICAL recorded risk is available, so no shelter list was inferred."
                    : "No public shelter record matches a district with a HIGH or CRITICAL recorded risk.";
            return """
                    SHELTERS
                    %s
                    This answer does not invent a shelter.
                    Data source: DRRAS public shelter records.
                    Data updated: unavailable.""".formatted(reason);
        }
        if (question.districts.isEmpty() && !question.affectedDistricts && selection.shelters.isEmpty()) {
            return """
                    CLARIFICATION
                    Which district should I check for shelters?
                    This answer does not invent a shelter.""";
        }
        StringBuilder text = new StringBuilder();
        text.append("SHELTERS\n");
        if (selection.shelters.isEmpty()) {
            text.append("No public shelter record matches this question.\n");
            text.append("This answer does not invent a shelter.\n");
        } else {
            text.append(shelterLines(selection.shelters)).append('\n');
        }
        text.append("Data source: DRRAS public shelter records.\n");
        text.append("Data updated: ").append(selection.updatedAt == null ? "unavailable" : selection.updatedAt).append('.');
        return text.toString();
    }

    private static String shelterLines(List<ShelterFact> shelters) {
        StringBuilder text = new StringBuilder();
        for (ShelterFact shelter : shelters) {
            text.append("- ").append(place(shelter.name())).append(", ").append(place(shelter.district()));
            text.append(". Status ").append(shelter.status() == null ? "not recorded" : shelter.status());
            text.append(". Capacity ").append(shelter.capacity());
            text.append(", occupied ").append(shelter.occupancy());
            text.append(", free beds ").append(shelter.freeBeds()).append('.');
            if (shelter.updatedAt() != null) {
                text.append(" Record updated ").append(shelter.updatedAt()).append('.');
            }
            text.append('\n');
        }
        return text.toString().trim();
    }

    private static String events(List<EventFact> events) {
        StringBuilder text = new StringBuilder("DISASTER EVENTS\n");
        for (EventFact event : events) {
            text.append("- ").append(label(event.type())).append(" in ").append(place(event.district()));
            text.append(". Status ").append(event.status() == null ? "not recorded" : event.status()).append('.');
            text.append(' ').append(timing(event.status()));
            if (event.start() != null) {
                text.append(" Started ").append(event.start()).append('.');
            }
            if (event.summary() != null && !event.summary().isBlank()) {
                text.append(' ').append(event.summary().trim());
            }
            text.append('\n');
        }
        return text.toString().trim();
    }

    private static String alertLines(List<AlertFact> alerts) {
        StringBuilder text = new StringBuilder("PUBLIC ALERTS\n");
        for (AlertFact alert : alerts) {
            text.append("- ").append(alert.severity() == null ? "ALERT" : alert.severity());
            text.append(": ").append(place(alert.title()));
            if (named(alert.district())) {
                text.append(" (").append(alert.district().trim()).append(')');
            }
            text.append('.');
            if (alert.message() != null && !alert.message().isBlank()) {
                text.append(' ').append(alert.message().trim());
            }
            text.append('\n');
        }
        return text.toString().trim();
    }

    private static String preparedness(Set<EmergencyType> types) {
        StringBuilder text = new StringBuilder();
        text.append("GENERAL PREPAREDNESS\n");
        text.append("This guidance is advisory and is not a new DRRAS disaster record.\n");
        if (types.isEmpty() || types.contains(EmergencyType.FLOOD)) {
            text.append("During flooding, move to higher ground, avoid floodwater, and follow official warnings.\n");
        }
        if (types.contains(EmergencyType.LANDSLIDE)) {
            text.append("During a landslide warning, avoid unstable slopes and follow official instructions.\n");
        }
        if (types.contains(EmergencyType.FIRE) || types.contains(EmergencyType.STORM)
                || types.contains(EmergencyType.TSUNAMI) || types.contains(EmergencyType.EARTHQUAKE)) {
            text.append("Follow official warnings and keep essential supplies ready.\n");
        }
        if (types.isEmpty()) {
            text.append("Follow official warnings and keep essential supplies ready.\n");
        }
        return text.toString().trim();
    }

    private static String facts(AssistantQuestion question, Selection selection) {
        StringBuilder text = new StringBuilder("Facts from DRRAS public records:\n");
        if (conversational(question)) {
            text.append("limit | The question does not name a district, risk level, or subject.\n");
            text.append("Do not add locations, levels, counts, or events that are not listed above.");
            return text.toString();
        }
        if (question.operationalRequest || question.kind == AssistantQuestion.Kind.OPERATIONAL) {
            text.append("limit | Operational actions and protected records are outside this answer.\n");
        }
        for (RiskAssessmentDTO risk : limit(selection.risks)) {
            text.append("risk | district=").append(place(risk.getDistrict()));
            text.append(" | zone=").append(place(risk.getZoneName()));
            text.append(" | recorded=").append(risk.getEffectiveLevel() == null ? "not recorded" : risk.getEffectiveLevel().name());
            if (risk.getDisasterTypeName() != null) {
                text.append(" | type=").append(risk.getDisasterTypeName());
            }
            if (risk.getDisasterStatusName() != null) {
                text.append(" | status=").append(risk.getDisasterStatusName());
                text.append(" | timing=").append(timingWord(risk.getDisasterStatusName()));
            }
            if (risk.getDisasterStartTime() != null) {
                text.append(" | started=").append(risk.getDisasterStartTime());
            }
            if (risk.getZoneUpdatedAt() != null) {
                text.append(" | updated=").append(risk.getZoneUpdatedAt());
            }
            text.append('\n');
        }
        for (EventFact event : selection.events) {
            text.append("event | type=").append(label(event.type()));
            text.append(" | district=").append(place(event.district()));
            text.append(" | status=").append(event.status() == null ? "not recorded" : event.status());
            text.append(" | timing=").append(timingWord(event.status()));
            if (event.start() != null) {
                text.append(" | started=").append(event.start());
            }
            text.append('\n');
        }
        for (ShelterFact shelter : selection.shelters) {
            text.append("shelter | name=").append(place(shelter.name()));
            text.append(" | district=").append(place(shelter.district()));
            text.append(" | status=").append(shelter.status() == null ? "not recorded" : shelter.status());
            text.append(" | capacity=").append(shelter.capacity());
            text.append(" | occupied=").append(shelter.occupancy());
            text.append(" | freeBeds=").append(shelter.freeBeds());
            text.append('\n');
        }
        for (AlertFact alert : selection.alerts) {
            text.append("alert | severity=").append(alert.severity() == null ? "not recorded" : alert.severity());
            text.append(" | title=").append(place(alert.title()));
            text.append(" | district=").append(place(alert.district()));
            text.append('\n');
        }
        if (selection.risks.isEmpty() && selection.events.isEmpty() && selection.shelters.isEmpty() && selection.alerts.isEmpty()) {
            text.append("limit | No matching public record was found.\n");
        }
        text.append("Do not add locations, levels, counts, or events that are not listed above.");
        return text.toString();
    }

    private static String fallback(AssistantQuestion question, Selection selection) {
        String conversational = AIChatServiceImpl.conversationalReply(question);
        if (conversational != null) {
            return conversational;
        }
        StringBuilder text = new StringBuilder();
        text.append("A generated explanation is not available right now. This is a short reading of the recorded levels.\n\n");
        if (question.operationalRequest || question.kind == AssistantQuestion.Kind.OPERATIONAL) {
            text.append("Protected operational details stay out of this explanation, and no record was changed. ");
        }
        if (question.kind == AssistantQuestion.Kind.RISK_LEVELS) {
            text.append("CRITICAL is the highest stored classification and HIGH is the next one. They describe assessments already saved in DRRAS. They are not a new forecast.\n\n");
        }
        if (selection.risks.isEmpty() && selection.events.isEmpty() && selection.shelters.isEmpty()) {
            text.append("There is no matching record to explain. A disaster that DRRAS has not recorded cannot be described.\n\nNothing was changed.");
            return text.toString();
        }
        text.append(levelExplanation(limit(selection.risks)));
        if (!selection.shelters.isEmpty()) {
            text.append("Public shelters on record: ").append(shelterExplanation(selection.shelters)).append("\n\n");
        }
        if (question.kind == AssistantQuestion.Kind.PRECAUTIONS || question.kind == AssistantQuestion.Kind.PLACE) {
            text.append(preparednessSentence(question.types)).append("\n\n");
        }
        text.append("These recommendations are advisory. Follow instructions from authorized emergency-management authorities.\n\nNothing was changed.");
        return text.toString();
    }

    private static String levelExplanation(List<RiskAssessmentDTO> risks) {
        Map<RiskLevel, List<String>> places = new LinkedHashMap<>();
        for (RiskAssessmentDTO risk : risks) {
            places.computeIfAbsent(risk.getEffectiveLevel(), ignored -> new ArrayList<>())
                    .add(place(risk.getDistrict()) + " (" + place(risk.getZoneName()) + ")");
        }
        StringBuilder text = new StringBuilder();
        appendLevel(text, places, RiskLevel.CRITICAL,
                "CRITICAL is the highest stored classification. Those places need priority attention, and residents should follow official warnings.");
        appendLevel(text, places, RiskLevel.HIGH,
                "HIGH is the next stored classification. Those places need close attention, and residents should stay alert to official warnings.");
        List<String> lower = new ArrayList<>();
        if (places.containsKey(RiskLevel.MEDIUM)) {
            lower.addAll(places.get(RiskLevel.MEDIUM));
        }
        if (places.containsKey(RiskLevel.LOW)) {
            lower.addAll(places.get(RiskLevel.LOW));
        }
        if (!lower.isEmpty()) {
            text.append("Classifications below HIGH are also on record. Official warnings still take priority over this explanation.\n\n");
            text.append("This applies to ").append(joinPlaces(lower)).append(".\n\n");
        }
        List<String> unassessed = new ArrayList<>();
        if (places.containsKey(RiskLevel.UNASSESSED)) {
            unassessed.addAll(places.get(RiskLevel.UNASSESSED));
        }
        if (places.containsKey(null)) {
            unassessed.addAll(places.get(null));
        }
        if (!unassessed.isEmpty()) {
            text.append("A recorded level was not available for ");
            text.append(joinPlaces(unassessed));
            text.append(", so no stronger classification was assumed. ");
        }
        return text.toString();
    }

    private static void appendLevel(
            StringBuilder text,
            Map<RiskLevel, List<String>> places,
            RiskLevel level,
            String meaning
    ) {
        List<String> named = places.get(level);
        if (named == null || named.isEmpty()) {
            return;
        }
        text.append(meaning).append("\n\nThis applies to ").append(joinPlaces(named)).append(".\n\n");
    }

    private static String shelterExplanation(List<ShelterFact> shelters) {
        List<String> named = new ArrayList<>();
        for (ShelterFact shelter : shelters) {
            named.add(place(shelter.name()) + " in " + place(shelter.district())
                    + " (" + (shelter.status() == null ? "status not recorded" : shelter.status())
                    + ", " + shelter.freeBeds() + " free beds)");
        }
        return joinPlaces(named) + ".";
    }

    private static String joinPlaces(List<String> places) {
        if (places.size() == 1) {
            return places.get(0);
        }
        if (places.size() == 2) {
            return places.get(0) + " and " + places.get(1);
        }
        return String.join(", ", places.subList(0, places.size() - 1)) + ", and " + places.get(places.size() - 1);
    }

    private static String preparednessSentence(Set<EmergencyType> types) {
        if (types.contains(EmergencyType.FLOOD) || types.isEmpty()) {
            return "Flood precautions are to move to higher ground, avoid floodwater, and follow official warnings.";
        }
        if (types.contains(EmergencyType.LANDSLIDE)) {
            return "Landslide precautions are to avoid unstable slopes and follow official warnings.";
        }
        return "Follow official warnings and keep essential supplies ready.";
    }

    private static String overview(List<RiskAssessmentDTO> risks) {
        int elevated = 0;
        for (RiskAssessmentDTO risk : risks) {
            if (rank(risk.getEffectiveLevel()) >= rank(RiskLevel.HIGH)) {
                elevated++;
            }
        }
        if (elevated > 1) {
            return "Several locations have recorded elevated disaster risks.";
        }
        if (elevated == 1) {
            return "One location has a recorded elevated disaster risk.";
        }
        if (risks.size() == 1) {
            return "One location has a recorded disaster risk below HIGH.";
        }
        return "Recorded risks for the matching locations are below HIGH.";
    }

    private static String interpretation(List<RiskAssessmentDTO> risks) {
        boolean critical = risks.stream().anyMatch(risk -> risk.getEffectiveLevel() == RiskLevel.CRITICAL);
        boolean high = risks.stream().anyMatch(risk -> risk.getEffectiveLevel() == RiskLevel.HIGH);
        if (critical) {
            return "Critical-risk locations require priority attention based on their recorded assessments.";
        }
        if (high) {
            return "High-risk locations require attention based on their recorded assessments.";
        }
        return "The matching records are below HIGH. No higher classification was added.";
    }

    private static String timing(String status) {
        return switch (timingWord(status)) {
            case "current" -> "This record is current.";
            case "historical" -> "This record is historical.";
            case "closed" -> "This record is closed.";
            default -> "This record is stored and is not confirmed as an active event.";
        };
    }

    private static String timingWord(String status) {
        if (status == null) {
            return "unknown";
        }
        return switch (status) {
            case "ACTIVE", "CONTAINED" -> "current";
            case "RESOLVED" -> "historical";
            case "DISMISSED" -> "closed";
            default -> "unconfirmed";
        };
    }

    private static boolean conversational(AssistantQuestion question) {
        return AIChatServiceImpl.conversationalReply(question) != null;
    }

    private static boolean placeMatches(RiskAssessmentDTO risk, Set<String> districts, Set<String> zoneHits) {
        boolean districtOk = districts.isEmpty() || (risk.getDistrict() != null && districts.stream()
                .anyMatch(district -> district.equalsIgnoreCase(risk.getDistrict().trim())));
        boolean zoneOk = zoneHits.isEmpty() || (risk.getZoneName() != null && zoneHits.contains(risk.getZoneName().toLowerCase(Locale.ROOT)));
        if (!districts.isEmpty() && !zoneHits.isEmpty()) {
            return districtOk && zoneOk;
        }
        return districtOk && zoneOk;
    }

    private static boolean districtMatches(String district, Set<String> wanted) {
        if (wanted.isEmpty()) {
            return true;
        }
        if (district == null || district.isBlank()) {
            return false;
        }
        for (String name : wanted) {
            if (name.equalsIgnoreCase(district.trim())) {
                return true;
            }
        }
        return false;
    }

    private static boolean typeMatches(String type, Set<EmergencyType> wanted) {
        if (wanted.isEmpty()) {
            return true;
        }
        if (type == null) {
            return false;
        }
        try {
            return wanted.contains(EmergencyType.valueOf(type.trim().toUpperCase(Locale.ROOT)));
        } catch (IllegalArgumentException exception) {
            return false;
        }
    }

    private static EmergencyType typeOf(RiskAssessmentDTO risk) {
        if (risk.getDisasterTypeName() == null || risk.getDisasterTypeName().isBlank()) {
            return null;
        }
        try {
            return EmergencyType.valueOf(risk.getDisasterTypeName().trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException exception) {
            return null;
        }
    }

    private static Set<String> matchedZones(String message, List<RiskAssessmentDTO> risks) {
        Set<String> hits = new LinkedHashSet<>();
        if (message == null || message.isBlank()) {
            return hits;
        }
        for (RiskAssessmentDTO risk : risks) {
            if (risk.getZoneName() == null || risk.getZoneName().isBlank()) {
                continue;
            }
            String lower = risk.getZoneName().toLowerCase(Locale.ROOT);
            if (message.contains(lower)) {
                hits.add(lower);
                continue;
            }
            for (String word : lower.split("[^a-z0-9]+")) {
                if (word.length() < 5 || ZONE_STOP.contains(word)) {
                    continue;
                }
                if (containsWord(message, word)) {
                    hits.add(lower);
                }
            }
        }
        return hits;
    }

    private static List<RiskAssessmentDTO> highestOnly(List<RiskAssessmentDTO> risks) {
        RiskLevel top = null;
        for (RiskAssessmentDTO risk : risks) {
            if (top == null || rank(risk.getEffectiveLevel()) > rank(top)) {
                top = risk.getEffectiveLevel();
            }
        }
        if (top == null) {
            return risks;
        }
        RiskLevel selected = top;
        return risks.stream().filter(risk -> risk.getEffectiveLevel() == selected).toList();
    }

    private static List<RiskAssessmentDTO> limit(List<RiskAssessmentDTO> risks) {
        if (risks.size() <= LIMIT) {
            return risks;
        }
        return risks.subList(0, LIMIT);
    }

    private static LocalDateTime latest(
            List<RiskAssessmentDTO> risks,
            List<EventFact> events,
            List<ShelterFact> shelters,
            List<AlertFact> alerts
    ) {
        LocalDateTime latest = null;
        for (RiskAssessmentDTO risk : risks) {
            latest = max(latest, risk.getZoneUpdatedAt());
            latest = max(latest, risk.getDisasterStartTime());
        }
        for (EventFact event : events) {
            latest = max(latest, event.updatedAt());
            latest = max(latest, event.start());
        }
        for (ShelterFact shelter : shelters) {
            latest = max(latest, shelter.updatedAt());
        }
        for (AlertFact alert : alerts) {
            latest = max(latest, alert.updatedAt());
        }
        return latest;
    }

    private static LocalDateTime max(LocalDateTime current, LocalDateTime candidate) {
        if (candidate == null) {
            return current;
        }
        if (current == null || candidate.isAfter(current)) {
            return candidate;
        }
        return current;
    }

    private static String place(String value) {
        if (value == null || value.isBlank() || "Unspecified".equalsIgnoreCase(value.trim())) {
            return "Unspecified";
        }
        return value.trim().replace("---", " ");
    }

    private static String label(String value) {
        if (value == null || value.isBlank()) {
            return "Unspecified";
        }
        String lower = value.trim().toLowerCase(Locale.ROOT).replace('_', ' ');
        return Character.toUpperCase(lower.charAt(0)) + lower.substring(1);
    }

    private static boolean named(String value) {
        return value != null && !value.isBlank() && !"Unspecified".equalsIgnoreCase(value.trim());
    }

    private static boolean containsWord(String lower, String word) {
        return Pattern.compile("(?<![a-z0-9])" + Pattern.quote(word) + "(?![a-z0-9])")
                .matcher(lower)
                .find();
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

    private record Selection(
            List<RiskAssessmentDTO> risks,
            List<EventFact> events,
            List<ShelterFact> shelters,
            List<AlertFact> alerts,
            List<String> sources,
            LocalDateTime updatedAt
    ) {
    }

}
