package lk.ijse.drras.service.geo;

import java.util.UUID;

public record GeoQuery(
        int page,
        int size,
        UUID disasterEventId,
        UUID zoneId,
        String district,
        String province,
        String status,
        String riskLevel,
        Double minLatitude,
        Double maxLatitude,
        Double minLongitude,
        Double maxLongitude,
        Double latitude,
        Double longitude,
        Double radiusKm
) {

    public boolean hasBox() {
        return minLatitude != null;
    }

    public boolean hasRadius() {
        return radiusKm != null;
    }

    public GeoMath.Box box() {
        return new GeoMath.Box(minLatitude, maxLatitude, minLongitude, maxLongitude);
    }
}
