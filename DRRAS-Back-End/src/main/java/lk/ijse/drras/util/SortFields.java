package lk.ijse.drras.util;

import org.springframework.data.domain.Sort;

import java.util.Set;

public final class SortFields {

    public static final Set<String> RESOURCE = Set.of("id", "name", "unit", "type", "createdAt", "updatedAt");
    public static final Set<String> INVENTORY = Set.of(
            "id", "quantityAvailable", "quantityReserved", "createdAt", "updatedAt");
    public static final Set<String> MOVEMENT = Set.of("id", "movementType", "quantity", "createdAt");
    public static final Set<String> VICTIM_REQUEST = Set.of(
            "id", "emergencyType", "assistanceType", "numberOfPeople", "priorityLevel", "status", "createdAt");
    public static final Set<String> DISASTER_EVENT = Set.of(
            "id", "disasterType", "status", "severity", "startTime", "createdAt");
    public static final Set<String> DISASTER_ZONE = Set.of(
            "id", "zoneName", "affectedPopulation", "vulnerabilityLevel", "createdAt");
    public static final Set<String> RESCUE_MISSION = Set.of("id", "status", "createdAt", "updatedAt");
    public static final Set<String> RESCUE_UPDATE = Set.of("id", "createdAt", "updatedAt");
    public static final Set<String> SHELTER = Set.of(
            "id", "name", "capacity", "currentOccupancy", "status", "createdAt");
    public static final Set<String> SHELTER_RESIDENT = Set.of(
            "id", "checkInTime", "checkOutTime", "peopleCount", "status", "createdAt");
    public static final Set<String> DONATION = Set.of("id", "type", "status", "createdAt", "updatedAt");
    public static final Set<String> DONATION_ITEM = Set.of("id", "quantity", "createdAt", "updatedAt");
    public static final Set<String> DONATION_PAYMENT = Set.of(
            "id", "amount", "currency", "paymentMethod", "createdAt");
    public static final Set<String> AID_PACKAGE = Set.of("id", "name", "type", "createdAt", "updatedAt");
    public static final Set<String> AID_PACKAGE_ITEM = Set.of("id", "quantity", "createdAt", "updatedAt");
    public static final Set<String> AID_DISTRIBUTION = Set.of(
            "id", "packageCount", "status", "createdAt", "updatedAt");
    public static final Set<String> DONOR = Set.of("id", "name", "createdAt", "updatedAt");
    public static final Set<String> ALERT = Set.of("id", "title", "severity", "active", "createdAt", "updatedAt");
    public static final Set<String> DAMAGE = Set.of("id", "damageType", "createdAt", "updatedAt");
    public static final Set<String> WEATHER = Set.of(
            "id", "temperature", "rainfall", "windSpeed", "humidity", "recordedAt", "createdAt");

    public static final Sort ID = Sort.by(Sort.Order.asc("id"));
    public static final Sort CREATED = Sort.by(Sort.Order.asc("createdAt"), Sort.Order.asc("id"));
    public static final Sort START = Sort.by(Sort.Order.desc("startTime"), Sort.Order.asc("id"));
    public static final Sort CHECK_IN = Sort.by(Sort.Order.asc("checkInTime"), Sort.Order.asc("id"));

    private SortFields() {
    }
}
