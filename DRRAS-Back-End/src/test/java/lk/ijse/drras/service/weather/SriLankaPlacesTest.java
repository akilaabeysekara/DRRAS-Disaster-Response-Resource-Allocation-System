package lk.ijse.drras.service.weather;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class SriLankaPlacesTest {

    @Test
    void colomboCoordinatesResolveToTheWesternProvince() {
        SriLankaPlaces.Place place = SriLankaPlaces.nearest(6.9271, 79.8612);

        assertThat(place.district()).isEqualTo("Colombo");
        assertThat(place.province()).isEqualTo("Western");
    }

    @Test
    void aPointFarOutsideSriLankaDoesNotInventADistrict() {
        assertThat(SriLankaPlaces.nearest(51.5074, -0.1278)).isNull();
    }
}
