package lk.ijse.drras.enums;

public enum TeamPackageStatus {
    ASSIGNED,
    COMPLETED,
    CANCELLED;

    public boolean isOpen() {
        return this == ASSIGNED;
    }
}
