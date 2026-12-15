package lk.ijse.drras.service.geo;

import lk.ijse.drras.exception.CustomException;

public final class GeoMath {

    public static final double EARTH_RADIUS_KM = 6371.0;
    private static final double KM_PER_DEGREE = 111.0;

    private GeoMath() {
    }

    public record Box(double minLatitude, double maxLatitude, double minLongitude, double maxLongitude) {

        public boolean contains(double latitude, double longitude) {
            return latitude >= minLatitude && latitude <= maxLatitude
                    && longitude >= minLongitude && longitude <= maxLongitude;
        }

        public boolean exceedsSpan(double degrees) {
            return maxLatitude - minLatitude > degrees || maxLongitude - minLongitude > degrees;
        }
    }

    public static Box around(double latitude, double longitude, double radiusKm) {
        double latDelta = radiusKm / KM_PER_DEGREE;
        double cosine = Math.cos(Math.toRadians(latitude));
        double lngDelta = Math.abs(cosine) < 1e-6 ? 180.0 : radiusKm / (KM_PER_DEGREE * Math.abs(cosine));
        return new Box(
                clamp(latitude - latDelta, -90, 90),
                clamp(latitude + latDelta, -90, 90),
                clamp(longitude - lngDelta, -180, 180),
                clamp(longitude + lngDelta, -180, 180)
        );
    }

    public static void requireCoordinate(Double latitude, Double longitude) {
        if (latitude == null || longitude == null
                || latitude.isNaN() || longitude.isNaN()
                || latitude.isInfinite() || longitude.isInfinite()
                || latitude < -90 || latitude > 90
                || longitude < -180 || longitude > 180) {
            throw new CustomException("Latitude must be between -90 and 90 and longitude between -180 and 180");
        }
    }

    public static double distanceKm(double latitude, double longitude, double otherLatitude, double otherLongitude) {
        double latDelta = Math.toRadians(otherLatitude - latitude);
        double lngDelta = Math.toRadians(otherLongitude - longitude);
        double lat1 = Math.toRadians(latitude);
        double lat2 = Math.toRadians(otherLatitude);
        double a = Math.sin(latDelta / 2) * Math.sin(latDelta / 2)
                + Math.cos(lat1) * Math.cos(lat2) * Math.sin(lngDelta / 2) * Math.sin(lngDelta / 2);
        return EARTH_RADIUS_KM * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
    }

    private static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }
}
