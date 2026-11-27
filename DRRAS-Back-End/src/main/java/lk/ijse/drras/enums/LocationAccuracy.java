package lk.ijse.drras.enums;

public enum LocationAccuracy {
    EXACT,
    APPROXIMATE,
    UNKNOWN,
    DISASTER_AREA;

    public boolean needsPoint() {
        return this == EXACT || this == APPROXIMATE;
    }
}
