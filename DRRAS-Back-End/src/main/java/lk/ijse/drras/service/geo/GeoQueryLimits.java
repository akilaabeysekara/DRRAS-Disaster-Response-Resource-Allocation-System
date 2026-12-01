package lk.ijse.drras.service.geo;

import lk.ijse.drras.exception.CustomException;

import java.util.EnumSet;
import java.util.UUID;

public final class GeoQueryLimits {

    public static final int DEFAULT_PAGE = 0;
    public static final int DEFAULT_SIZE = 100;
    public static final int MAX_SIZE = 200;
    public static final int MAX_WINDOW = 2_000;
    public static final double MAX_SPAN_DEGREES = 5;
    public static final double MAX_RADIUS_KM = 50;

    public enum Filter {
        DISASTER, ZONE, DISTRICT, PROVINCE, STATUS, RISK
    }

    private GeoQueryLimits() {
    }

    public static GeoQuery parse(
            Integer page,
            Integer size,
            String disasterEventId,
            String zoneId,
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
            Double radiusKm,
            EnumSet<Filter> accepted
    ) {
        int resolvedPage = page == null ? DEFAULT_PAGE : page;
        int resolvedSize = size == null ? DEFAULT_SIZE : size;
        if (resolvedPage < 0) {
            throw new CustomException("Page cannot be negative");
        }
        if (resolvedSize < 1 || resolvedSize > MAX_SIZE) {
            throw new CustomException("Page size must be between 1 and 200");
        }
        if ((long) resolvedPage * resolvedSize > MAX_WINDOW) {
            throw new CustomException("Page window cannot pass 2,000 rows");
        }

        rejectUnsupported(disasterEventId, accepted, Filter.DISASTER, "disasterEventId");
        rejectUnsupported(zoneId, accepted, Filter.ZONE, "zoneId");
        rejectUnsupported(district, accepted, Filter.DISTRICT, "district");
        rejectUnsupported(province, accepted, Filter.PROVINCE, "province");
        rejectUnsupported(status, accepted, Filter.STATUS, "status");
        rejectUnsupported(riskLevel, accepted, Filter.RISK, "riskLevel");

        boolean anyBox = minLatitude != null || maxLatitude != null || minLongitude != null || maxLongitude != null;
        if (anyBox && (minLatitude == null || maxLatitude == null || minLongitude == null || maxLongitude == null)) {
            throw new CustomException("A bounding box needs minimum and maximum latitude and longitude");
        }
        if (anyBox) {
            if (minLatitude >= maxLatitude || minLongitude >= maxLongitude) {
                throw new CustomException("Bounding box minimum must be less than maximum");
            }
            if (maxLatitude - minLatitude > MAX_SPAN_DEGREES || maxLongitude - minLongitude > MAX_SPAN_DEGREES) {
                throw new CustomException("Bounding box span cannot exceed 5 degrees");
            }
        }

        boolean anyCentre = latitude != null || longitude != null || radiusKm != null;
        if (anyCentre && (latitude == null || longitude == null || radiusKm == null)) {
            throw new CustomException("A radius query needs a centre and a radius");
        }
        if (radiusKm != null && (radiusKm <= 0 || radiusKm > MAX_RADIUS_KM)) {
            throw new CustomException("Radius must be greater than 0 and at most 50 kilometres");
        }
        if (radiusKm != null && anyBox) {
            if (!new GeoMath.Box(minLatitude, maxLatitude, minLongitude, maxLongitude).contains(latitude, longitude)) {
                throw new CustomException("Radius centre must lie inside the bounding box");
            }
        }

        String resolvedDistrict = blankToNull(district);
        String resolvedProvince = blankToNull(province);
        String resolvedStatus = blankToNull(status);
        String resolvedRisk = blankToNull(riskLevel);
        UUID disasterId = parseId(blankToNull(disasterEventId), "Disaster event is not valid");
        UUID resolvedZoneId = parseId(blankToNull(zoneId), "Zone is not valid");

        boolean scoped = disasterId != null || resolvedZoneId != null
                || resolvedDistrict != null || resolvedProvince != null
                || anyBox || radiusKm != null;
        if (!scoped) {
            throw new CustomException("A map query needs a disaster, zone, district, province, bounding box, or radius");
        }

        Double searchMinLat = minLatitude;
        Double searchMaxLat = maxLatitude;
        Double searchMinLng = minLongitude;
        Double searchMaxLng = maxLongitude;
        if (radiusKm != null && !anyBox) {
            GeoMath.Box around = GeoMath.around(latitude, longitude, radiusKm);
            searchMinLat = around.minLatitude();
            searchMaxLat = around.maxLatitude();
            searchMinLng = around.minLongitude();
            searchMaxLng = around.maxLongitude();
        }

        return new GeoQuery(
                resolvedPage,
                resolvedSize,
                disasterId,
                resolvedZoneId,
                resolvedDistrict,
                resolvedProvince,
                resolvedStatus,
                resolvedRisk,
                searchMinLat,
                searchMaxLat,
                searchMinLng,
                searchMaxLng,
                latitude,
                longitude,
                radiusKm
        );
    }

    public static <T> java.util.List<T> page(java.util.List<T> rows, GeoQuery query) {
        int from = query.page() * query.size();
        if (from >= rows.size()) {
            return java.util.List.of();
        }
        return rows.subList(from, Math.min(from + query.size(), rows.size()));
    }

    private static void rejectUnsupported(String value, EnumSet<Filter> accepted, Filter filter, String name) {
        if (blankToNull(value) != null && !accepted.contains(filter)) {
            throw new CustomException("This layer does not accept " + name);
        }
    }

    private static String blankToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }

    private static UUID parseId(String value, String message) {
        if (value == null) {
            return null;
        }
        try {
            return UUID.fromString(value);
        } catch (IllegalArgumentException exception) {
            throw new CustomException(message);
        }
    }
}
