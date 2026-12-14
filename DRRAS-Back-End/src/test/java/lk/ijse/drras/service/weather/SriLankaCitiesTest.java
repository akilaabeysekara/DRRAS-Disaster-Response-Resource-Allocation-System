package lk.ijse.drras.service.weather;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class SriLankaCitiesTest {

    private static final List<String> PROVINCES = List.of(
            "Central",
            "Eastern",
            "North Central",
            "North Western",
            "Northern",
            "Sabaragamuwa",
            "Southern",
            "Uva",
            "Western"
    );

    private static final List<String> DISTRICTS = List.of(
            "Ampara",
            "Anuradhapura",
            "Badulla",
            "Batticaloa",
            "Colombo",
            "Galle",
            "Gampaha",
            "Hambantota",
            "Jaffna",
            "Kalutara",
            "Kandy",
            "Kegalle",
            "Kilinochchi",
            "Kurunegala",
            "Mannar",
            "Matale",
            "Matara",
            "Monaragala",
            "Mullaitivu",
            "Nuwara Eliya",
            "Polonnaruwa",
            "Puttalam",
            "Ratnapura",
            "Trincomalee",
            "Vavuniya"
    );

    @Test
    void everyDistrictIsRepresentedAndTheListFollowsProvinceThenDistrict() {
        List<SriLankaCities.City> cities = SriLankaCities.majorCities();

        assertThat(cities).hasSize(25);
        assertThat(cities).extracting(SriLankaCities.City::district).containsExactlyInAnyOrderElementsOf(DISTRICTS);
        assertThat(cities).extracting(SriLankaCities.City::name).containsExactlyInAnyOrderElementsOf(DISTRICTS);

        String previousProvince = "";
        String previousDistrict = "";
        String previousCity = "";
        for (SriLankaCities.City city : cities) {
            assertThat(city.latitude()).isBetween(5.5, 10.0);
            assertThat(city.longitude()).isBetween(79.4, 82.0);
            int provinceOrder = Integer.compare(PROVINCES.indexOf(previousProvince), PROVINCES.indexOf(city.province()));
            if (previousProvince.isEmpty()) {
                provinceOrder = -1;
            }
            assertThat(provinceOrder).isLessThanOrEqualTo(0);
            if (city.province().equals(previousProvince)) {
                int districtOrder = previousDistrict.compareTo(city.district());
                assertThat(districtOrder).isLessThanOrEqualTo(0);
                if (city.district().equals(previousDistrict)) {
                    assertThat(previousCity).isLessThan(city.name());
                }
            }
            previousProvince = city.province();
            previousDistrict = city.district();
            previousCity = city.name();
        }

        assertThat(cities.get(0).name()).isEqualTo("Kandy");
        assertThat(cities.get(cities.size() - 1).name()).isEqualTo("Kalutara");
    }
}
