package lk.ijse.drras.service.weather;

/**
 * Nearest Sri Lankan district for a coordinate. The anchors match the frontend
 * place list so a dashboard observation and a manual form agree on the district.
 */
public final class SriLankaPlaces {

    public record Place(String district, String province) {
    }

    private record Anchor(double latitude, double longitude, String district, String province) {
    }

    private static final double MAX_MATCH_KM = 60;

    private static final Anchor[] ANCHORS = {
            anchor(6.9271, 79.8612, "Colombo", "Western"),
            anchor(6.856, 79.861, "Colombo", "Western"),
            anchor(6.773, 79.882, "Colombo", "Western"),
            anchor(7.091, 79.999, "Gampaha", "Western"),
            anchor(7.208, 79.836, "Gampaha", "Western"),
            anchor(6.585, 79.961, "Kalutara", "Western"),
            anchor(6.714, 79.903, "Kalutara", "Western"),
            anchor(7.291, 80.634, "Kandy", "Central"),
            anchor(7.164, 80.57, "Kandy", "Central"),
            anchor(7.468, 80.623, "Matale", "Central"),
            anchor(7.86, 80.649, "Matale", "Central"),
            anchor(6.95, 80.789, "Nuwara Eliya", "Central"),
            anchor(6.892, 80.596, "Nuwara Eliya", "Central"),
            anchor(6.033, 80.217, "Galle", "Southern"),
            anchor(6.141, 80.102, "Galle", "Southern"),
            anchor(5.974, 80.362, "Galle", "Southern"),
            anchor(5.955, 80.549, "Matara", "Southern"),
            anchor(5.974, 80.43, "Matara", "Southern"),
            anchor(6.124, 81.119, "Hambantota", "Southern"),
            anchor(6.024, 80.797, "Hambantota", "Southern"),
            anchor(6.279, 81.287, "Hambantota", "Southern"),
            anchor(9.661, 80.025, "Jaffna", "Northern"),
            anchor(9.381, 80.377, "Kilinochchi", "Northern"),
            anchor(8.981, 79.904, "Mannar", "Northern"),
            anchor(8.754, 80.498, "Vavuniya", "Northern"),
            anchor(9.267, 80.814, "Mullaitivu", "Northern"),
            anchor(8.587, 81.215, "Trincomalee", "Eastern"),
            anchor(7.717, 81.7, "Batticaloa", "Eastern"),
            anchor(7.291, 81.672, "Ampara", "Eastern"),
            anchor(7.409, 81.835, "Ampara", "Eastern"),
            anchor(7.486, 80.365, "Kurunegala", "North Western"),
            anchor(8.036, 79.828, "Puttalam", "North Western"),
            anchor(7.576, 79.795, "Puttalam", "North Western"),
            anchor(8.311, 80.404, "Anuradhapura", "North Central"),
            anchor(7.94, 81.019, "Polonnaruwa", "North Central"),
            anchor(6.993, 81.055, "Badulla", "Uva"),
            anchor(6.826, 80.986, "Badulla", "Uva"),
            anchor(6.873, 81.351, "Monaragala", "Uva"),
            anchor(6.683, 80.399, "Ratnapura", "Sabaragamuwa"),
            anchor(6.344, 80.849, "Ratnapura", "Sabaragamuwa"),
            anchor(7.251, 80.346, "Kegalle", "Sabaragamuwa")
    };

    private SriLankaPlaces() {
    }

    public static Place nearest(double latitude, double longitude) {
        if (!Double.isFinite(latitude) || !Double.isFinite(longitude)) {
            return null;
        }
        Anchor nearest = ANCHORS[0];
        double nearestKm = distanceKm(latitude, longitude, nearest.latitude, nearest.longitude);
        for (int index = 1; index < ANCHORS.length; index++) {
            Anchor anchor = ANCHORS[index];
            double km = distanceKm(latitude, longitude, anchor.latitude, anchor.longitude);
            if (km < nearestKm) {
                nearest = anchor;
                nearestKm = km;
            }
        }
        if (nearestKm > MAX_MATCH_KM) {
            return null;
        }
        return new Place(nearest.district, nearest.province);
    }

    public static double distanceKm(double latitude, double longitude, double otherLatitude, double otherLongitude) {
        double latitudeDelta = Math.toRadians(otherLatitude - latitude);
        double longitudeDelta = Math.toRadians(otherLongitude - longitude);
        double start = Math.toRadians(latitude);
        double end = Math.toRadians(otherLatitude);
        double haversine = Math.sin(latitudeDelta / 2) * Math.sin(latitudeDelta / 2)
                + Math.cos(start) * Math.cos(end) * Math.sin(longitudeDelta / 2) * Math.sin(longitudeDelta / 2);
        return 6371 * 2 * Math.atan2(Math.sqrt(haversine), Math.sqrt(1 - haversine));
    }

    private static Anchor anchor(double latitude, double longitude, String district, String province) {
        return new Anchor(latitude, longitude, district, province);
    }
}
