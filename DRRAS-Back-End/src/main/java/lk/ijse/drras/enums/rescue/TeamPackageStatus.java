package lk.ijse.drras.enums.rescue;

public enum TeamPackageStatus {
    ASSIGNED,
    COMPLETED,
    CANCELLED;

    public boolean isOpen() {
        return this == ASSIGNED;
    }
}
