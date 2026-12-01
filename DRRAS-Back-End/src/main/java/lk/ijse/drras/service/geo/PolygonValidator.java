package lk.ijse.drras.service.geo;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import lk.ijse.drras.exception.CustomException;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class PolygonValidator {

    private static final double EPSILON = 1e-9;

    private final ObjectMapper objectMapper;

    public PolygonValidator(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public String normalize(String geoJson) {
        return write(readRing(geoJson));
    }

    public boolean contains(String normalizedGeoJson, double longitude, double latitude) {
        List<double[]> ring = readRing(normalizedGeoJson);
        if (onBoundary(ring, longitude, latitude)) {
            return true;
        }
        boolean inside = false;
        for (int index = 0; index < ring.size() - 1; index++) {
            double[] start = ring.get(index);
            double[] end = ring.get(index + 1);
            boolean crosses = (start[1] > latitude) != (end[1] > latitude)
                    && longitude < (end[0] - start[0]) * (latitude - start[1]) / (end[1] - start[1]) + start[0];
            if (crosses) {
                inside = !inside;
            }
        }
        return inside;
    }

    public GeoMath.Box bounds(String normalizedGeoJson) {
        List<double[]> ring = readRing(normalizedGeoJson);
        double minLat = Double.POSITIVE_INFINITY;
        double maxLat = Double.NEGATIVE_INFINITY;
        double minLng = Double.POSITIVE_INFINITY;
        double maxLng = Double.NEGATIVE_INFINITY;
        for (double[] point : ring) {
            minLng = Math.min(minLng, point[0]);
            maxLng = Math.max(maxLng, point[0]);
            minLat = Math.min(minLat, point[1]);
            maxLat = Math.max(maxLat, point[1]);
        }
        return new GeoMath.Box(minLat, maxLat, minLng, maxLng);
    }

    private List<double[]> readRing(String geoJson) {
        if (geoJson == null || geoJson.isBlank()) {
            throw new CustomException("A zone boundary must be a GeoJSON polygon");
        }
        JsonNode root;
        try {
            root = objectMapper.readTree(geoJson);
        } catch (Exception exception) {
            throw new CustomException("A zone boundary must be a GeoJSON polygon");
        }
        if (!root.isObject() || !"Polygon".equals(root.path("type").asText())) {
            throw new CustomException("A zone boundary must be a GeoJSON polygon");
        }
        JsonNode coordinates = root.get("coordinates");
        if (coordinates == null || !coordinates.isArray() || coordinates.isEmpty()) {
            throw new CustomException("A zone boundary must be a GeoJSON polygon");
        }
        if (coordinates.size() > 1) {
            throw new CustomException("Holes are not supported in this version");
        }
        JsonNode ringNode = coordinates.get(0);
        if (!ringNode.isArray() || ringNode.size() < 4) {
            throw new CustomException("Polygon ring must be closed");
        }
        List<double[]> ring = new ArrayList<>();
        for (JsonNode point : ringNode) {
            if (!point.isArray() || point.size() != 2 || !point.get(0).isNumber() || !point.get(1).isNumber()) {
                throw new CustomException("Polygon coordinates must be longitude then latitude");
            }
            double longitude = point.get(0).asDouble();
            double latitude = point.get(1).asDouble();
            if (latitude < -90 || latitude > 90 || longitude < -180 || longitude > 180
                    || Double.isNaN(latitude) || Double.isNaN(longitude)) {
                throw new CustomException("Polygon coordinates must be longitude then latitude within range");
            }
            ring.add(new double[]{longitude, latitude});
        }
        double[] first = ring.get(0);
        double[] last = ring.get(ring.size() - 1);
        if (!same(first, last)) {
            throw new CustomException("Polygon ring must be closed");
        }
        for (int index = 1; index < ring.size(); index++) {
            if (same(ring.get(index - 1), ring.get(index))) {
                throw new CustomException("Polygon ring has consecutive duplicate points");
            }
        }
        if (selfIntersects(ring)) {
            throw new CustomException("Polygon ring intersects itself");
        }
        if (area(ring) <= EPSILON) {
            throw new CustomException("Polygon has no area");
        }
        return ring;
    }

    private String write(List<double[]> ring) {
        ObjectNode polygon = objectMapper.createObjectNode();
        polygon.put("type", "Polygon");
        ArrayNode coordinates = polygon.putArray("coordinates");
        ArrayNode exterior = coordinates.addArray();
        for (double[] point : ring) {
            ArrayNode pair = exterior.addArray();
            pair.add(point[0]);
            pair.add(point[1]);
        }
        try {
            return objectMapper.writeValueAsString(polygon);
        } catch (Exception exception) {
            throw new CustomException("A zone boundary must be a GeoJSON polygon");
        }
    }

    private static boolean selfIntersects(List<double[]> ring) {
        int edges = ring.size() - 1;
        for (int left = 0; left < edges; left++) {
            for (int right = left + 1; right < edges; right++) {
                if (right == left + 1 || (left == 0 && right == edges - 1)) {
                    continue;
                }
                if (segmentsIntersect(ring.get(left), ring.get(left + 1), ring.get(right), ring.get(right + 1))) {
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean segmentsIntersect(double[] a, double[] b, double[] c, double[] d) {
        int o1 = orientation(a, b, c);
        int o2 = orientation(a, b, d);
        int o3 = orientation(c, d, a);
        int o4 = orientation(c, d, b);
        if (o1 != o2 && o3 != o4) {
            return true;
        }
        return (o1 == 0 && onSegment(a, c, b))
                || (o2 == 0 && onSegment(a, d, b))
                || (o3 == 0 && onSegment(c, a, d))
                || (o4 == 0 && onSegment(c, b, d));
    }

    private static int orientation(double[] a, double[] b, double[] c) {
        double value = (b[1] - a[1]) * (c[0] - b[0]) - (b[0] - a[0]) * (c[1] - b[1]);
        if (Math.abs(value) <= EPSILON) {
            return 0;
        }
        return value > 0 ? 1 : -1;
    }

    private static boolean onSegment(double[] a, double[] point, double[] b) {
        return point[0] <= Math.max(a[0], b[0]) + EPSILON
                && point[0] >= Math.min(a[0], b[0]) - EPSILON
                && point[1] <= Math.max(a[1], b[1]) + EPSILON
                && point[1] >= Math.min(a[1], b[1]) - EPSILON;
    }

    private static boolean onBoundary(List<double[]> ring, double longitude, double latitude) {
        double[] point = {longitude, latitude};
        for (int index = 0; index < ring.size() - 1; index++) {
            double[] start = ring.get(index);
            double[] end = ring.get(index + 1);
            if (orientation(start, end, point) == 0 && onSegment(start, point, end)) {
                return true;
            }
        }
        return false;
    }

    private static double area(List<double[]> ring) {
        double sum = 0;
        for (int index = 0; index < ring.size() - 1; index++) {
            double[] start = ring.get(index);
            double[] end = ring.get(index + 1);
            sum += start[0] * end[1] - end[0] * start[1];
        }
        return Math.abs(sum) / 2;
    }

    private static boolean same(double[] left, double[] right) {
        return Math.abs(left[0] - right[0]) <= EPSILON && Math.abs(left[1] - right[1]) <= EPSILON;
    }
}
