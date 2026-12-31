package lk.ijse.drras.service.assistant.impl;

import lk.ijse.drras.enums.disaster.EmergencyType;
import lk.ijse.drras.enums.disaster.RiskLevel;
import lk.ijse.drras.service.weather.SriLankaCities;

import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Reads a public question for districts, risk levels, and disaster types that already exist in DRRAS.
 * Operational wording is detected so the public answer can refuse it without using it as a fact.
 */
final class AssistantQuestion {

    enum Kind {
        RISKS,
        PLACE,
        SHELTERS,
        PRECAUTIONS,
        RISK_LEVELS,
        OPERATIONAL,
        GREETING,
        ACKNOWLEDGEMENT,
        CLARIFY,
        GENERAL
    }

    private static final Pattern OPERATIONAL = Pattern.compile(
            "\\b(victim|household|donor|inventory|stock|shortage|allocat\\w*|reserv\\w*|rescue|mission|approve|password|check-?in)\\b",
            Pattern.CASE_INSENSITIVE);
    private static final Pattern AMBIGUOUS = Pattern.compile(
            "^(what about( that| this| it)?|and that|there|that area|this area|it|explain)\\??$",
            Pattern.CASE_INSENSITIVE);
    private static final Pattern GREETING = Pattern.compile(
            "^(hi|hello|hey|thanks|thank you|good (morning|afternoon|evening))\\b[.! ]*$",
            Pattern.CASE_INSENSITIVE);
    private static final Pattern ACKNOWLEDGEMENT = Pattern.compile(
            "^(thanks|thank you|thankyou)( so much| a lot| very much)?[.! ]*$",
            Pattern.CASE_INSENSITIVE);
    private static final Pattern HELP = Pattern.compile(
            "^(help|help me|please help|can you help|could you help|i need help|i need some help|need help|assistance|i need assistance)[.!? ]*$",
            Pattern.CASE_INSENSITIVE);

    final Kind kind;
    final Set<String> districts;
    final Set<RiskLevel> levels;
    final Set<EmergencyType> types;
    final boolean highest;
    final boolean affectedDistricts;
    final boolean openShelters;
    final boolean operationalRequest;
    final String normalized;

    private AssistantQuestion(
            Kind kind,
            Set<String> districts,
            Set<RiskLevel> levels,
            Set<EmergencyType> types,
            boolean highest,
            boolean affectedDistricts,
            boolean openShelters,
            boolean operationalRequest,
            String normalized
    ) {
        this.kind = kind;
        this.districts = districts;
        this.levels = levels;
        this.types = types;
        this.highest = highest;
        this.affectedDistricts = affectedDistricts;
        this.openShelters = openShelters;
        this.operationalRequest = operationalRequest;
        this.normalized = normalized;
    }

    static AssistantQuestion parse(String message) {
        String normalized = message == null ? "" : message.trim().replaceAll("\\s+", " ");
        String lower = normalized.toLowerCase(Locale.ROOT);
        if (lower.isBlank() || lower.length() < 2 || AMBIGUOUS.matcher(lower).matches()) {
            return unanswered(Kind.CLARIFY, lower);
        }
        if (ACKNOWLEDGEMENT.matcher(lower).matches()) {
            return unanswered(Kind.ACKNOWLEDGEMENT, lower);
        }
        if (GREETING.matcher(lower).matches()) {
            return unanswered(Kind.GREETING, lower);
        }

        Set<String> districts = districtsIn(lower);
        Set<RiskLevel> levels = levelsIn(lower);
        Set<EmergencyType> types = typesIn(lower);
        boolean highest = lower.contains("highest") || lower.contains("most severe") || lower.contains("top risk");
        boolean affectedDistricts = lower.contains("affected district");
        boolean openShelters = lower.contains("available") || containsWord(lower, "open");
        boolean shelters = containsAny(lower, "shelter", "refuge", "safe place", "evacuation centre", "evacuation center");
        boolean precautions = containsAny(lower, "precaution", "prepare", "preparedness", "safety", "what should", "what to do", "during ");
        boolean explainLevels = (lower.contains("difference") || lower.contains("mean") || lower.contains("between"))
                && (lower.contains("risk") || !levels.isEmpty());
        boolean operational = OPERATIONAL.matcher(lower).find();
        boolean riskIntent = riskIntent(lower, levels, types, highest, affectedDistricts);
        if (HELP.matcher(lower).matches()
                && districts.isEmpty()
                && levels.isEmpty()
                && types.isEmpty()
                && !shelters
                && !precautions
                && !operational
                && !explainLevels) {
            return unanswered(Kind.CLARIFY, lower);
        }

        Kind kind;
        if (explainLevels && !shelters && !precautions && districts.isEmpty()) {
            kind = Kind.RISK_LEVELS;
        } else if (precautions && !operational) {
            kind = Kind.PRECAUTIONS;
        } else if (shelters && !operational) {
            kind = Kind.SHELTERS;
        } else if (operational && districts.isEmpty() && !shelters) {
            kind = Kind.OPERATIONAL;
        } else if (!districts.isEmpty()) {
            kind = Kind.PLACE;
        } else if (riskIntent) {
            kind = Kind.RISKS;
        } else {
            kind = Kind.GENERAL;
        }
        return new AssistantQuestion(
                kind, districts, levels, types, highest, affectedDistricts, openShelters, operational, lower);
    }

    private static AssistantQuestion unanswered(Kind kind, String lower) {
        return new AssistantQuestion(kind, Set.of(), Set.of(), Set.of(), false, false, false, false, lower);
    }

    boolean asksOperationalSupport() {
        return operationalRequest || kind == Kind.OPERATIONAL;
    }

    boolean includeEvents() {
        return kind == Kind.RISKS || kind == Kind.PLACE || kind == Kind.PRECAUTIONS;
    }

    boolean includeShelters() {
        return kind == Kind.SHELTERS || kind == Kind.PLACE;
    }

    boolean includeAlerts() {
        return kind == Kind.PLACE || kind == Kind.RISKS || kind == Kind.PRECAUTIONS;
    }

    private static Set<String> districtsIn(String lower) {
        List<String> names = SriLankaCities.majorCities().stream()
                .map(SriLankaCities.City::district)
                .distinct()
                .sorted(Comparator.comparingInt(String::length).reversed())
                .toList();
        Set<String> found = new LinkedHashSet<>();
        for (String name : names) {
            if (phrase(lower, name)) {
                found.add(name);
            }
        }
        List<String> provinces = SriLankaCities.majorCities().stream()
                .map(SriLankaCities.City::province)
                .distinct()
                .sorted(Comparator.comparingInt(String::length).reversed())
                .toList();
        for (String province : provinces) {
            if (!phrase(lower, province)) {
                continue;
            }
            for (SriLankaCities.City city : SriLankaCities.majorCities()) {
                if (province.equals(city.province())) {
                    found.add(city.district());
                }
            }
        }
        return Set.copyOf(found);
    }

    private static Set<RiskLevel> levelsIn(String lower) {
        Set<RiskLevel> levels = new LinkedHashSet<>();
        if (containsWord(lower, "critical")) {
            levels.add(RiskLevel.CRITICAL);
        }
        if (containsWord(lower, "high")) {
            levels.add(RiskLevel.HIGH);
        }
        if (containsWord(lower, "medium")) {
            levels.add(RiskLevel.MEDIUM);
        }
        if (containsWord(lower, "low")) {
            levels.add(RiskLevel.LOW);
        }
        if (containsWord(lower, "unassessed")) {
            levels.add(RiskLevel.UNASSESSED);
        }
        return Set.copyOf(levels);
    }

    private static Set<EmergencyType> typesIn(String lower) {
        Set<EmergencyType> types = new LinkedHashSet<>();
        if (containsWord(lower, "flood") || lower.contains("flood-") || lower.contains("flooding")) {
            types.add(EmergencyType.FLOOD);
        }
        if (containsWord(lower, "landslide")) {
            types.add(EmergencyType.LANDSLIDE);
        }
        if (containsWord(lower, "earthquake")) {
            types.add(EmergencyType.EARTHQUAKE);
        }
        if (containsWord(lower, "tsunami")) {
            types.add(EmergencyType.TSUNAMI);
        }
        if (containsWord(lower, "storm")) {
            types.add(EmergencyType.STORM);
        }
        if (containsWord(lower, "fire")) {
            types.add(EmergencyType.FIRE);
        }
        return Set.copyOf(types);
    }

    private static boolean phrase(String lower, String name) {
        return Pattern.compile("(?<![a-z])" + Pattern.quote(name.toLowerCase(Locale.ROOT)) + "(?![a-z])")
                .matcher(lower)
                .find();
    }

    private static boolean containsWord(String lower, String word) {
        return phrase(lower, word);
    }

    private static boolean containsAny(String lower, String... parts) {
        for (String part : parts) {
            if (lower.contains(part)) {
                return true;
            }
        }
        return false;
    }

    private static boolean riskIntent(
            String lower,
            Set<RiskLevel> levels,
            Set<EmergencyType> types,
            boolean highest,
            boolean affectedDistricts
    ) {
        if (!levels.isEmpty() || !types.isEmpty() || highest || affectedDistricts) {
            return true;
        }
        return containsAny(
                lower,
                "risk",
                "disaster",
                "emergency",
                "happening",
                "situation",
                "affected",
                "zone",
                "recorded",
                "prone",
                "classification");
    }
}
