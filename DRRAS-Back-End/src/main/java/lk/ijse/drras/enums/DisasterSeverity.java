package lk.ijse.drras.enums;

public enum DisasterSeverity {
    LOW,
    MEDIUM,
    HIGH;

    public int riskPoints() {
        return switch (this) {
            case LOW -> 30;
            case MEDIUM -> 60;
            case HIGH -> 100;
        };
    }
}
