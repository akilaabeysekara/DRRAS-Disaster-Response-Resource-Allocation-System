package lk.ijse.drras.enums.geo;

public enum LocationAccuracy {
    EXACT,
    APPROXIMATE,
    UNKNOWN,
    DISASTER_AREA;

    public boolean needsPoint() {
        return this == EXACT || this == APPROXIMATE;
    }
}
