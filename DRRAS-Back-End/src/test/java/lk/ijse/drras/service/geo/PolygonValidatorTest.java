package lk.ijse.drras.service.geo;

import com.fasterxml.jackson.databind.ObjectMapper;
import lk.ijse.drras.exception.CustomException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PolygonValidatorTest {

    private final PolygonValidator validator = new PolygonValidator(new ObjectMapper());

    @Test
    void acceptsOneClosedRingAndTreatsTheBoundaryAsInside() {
        String polygon = validator.normalize("""
                {"type":"Polygon","coordinates":[[[79.8,6.8],[79.9,6.8],[79.9,6.9],[79.8,6.9],[79.8,6.8]]]}
                """);

        assertThat(validator.contains(polygon, 79.85, 6.85)).isTrue();
        assertThat(validator.contains(polygon, 79.85, 6.8)).isTrue();
        assertThat(validator.contains(polygon, 80.1, 6.85)).isFalse();
    }

    @Test
    void rejectsOpenRingsHolesSwappedAxesSelfIntersectionsAndZeroArea() {
        assertThatThrownBy(() -> validator.normalize("""
                {"type":"Polygon","coordinates":[[[0,0],[1,0],[1,1],[0,1]]]}
                """)).isInstanceOf(CustomException.class).hasMessage("Polygon ring must be closed");
        assertThatThrownBy(() -> validator.normalize("""
                {"type":"Polygon","coordinates":[[[0,0],[2,0],[2,2],[0,2],[0,0]],[[0.2,0.2],[0.4,0.2],[0.4,0.4],[0.2,0.4],[0.2,0.2]]]}
                """)).isInstanceOf(CustomException.class).hasMessage("Holes are not supported in this version");
        assertThatThrownBy(() -> validator.normalize("""
                {"type":"Polygon","coordinates":[[[10,120],[11,120],[11,121],[10,121],[10,120]]]}
                """)).isInstanceOf(CustomException.class).hasMessage("Polygon coordinates must be longitude then latitude within range");
        assertThatThrownBy(() -> validator.normalize("""
                {"type":"Polygon","coordinates":[[[0,0],[2,2],[0,2],[2,0],[0,0]]]}
                """)).isInstanceOf(CustomException.class).hasMessage("Polygon ring intersects itself");
        assertThatThrownBy(() -> validator.normalize("""
                {"type":"Polygon","coordinates":[[[0,0],[1,0],[2,0],[0,0]]]}
                """)).isInstanceOf(CustomException.class).hasMessage("Polygon has no area");
    }
}
