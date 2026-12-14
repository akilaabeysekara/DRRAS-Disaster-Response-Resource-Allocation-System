package lk.ijse.drras.service.weather;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * One live-weather point for each of Sri Lanka's 25 districts.
 * Ordered by province, then district.
 */
public final class SriLankaCities {

    public record City(String name, String district, String province, double latitude, double longitude) {
    }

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

    private static final List<City> CITIES = sort(List.of(
            city("Kandy", "Kandy", "Central", 7.291, 80.634),
            city("Matale", "Matale", "Central", 7.468, 80.623),
            city("Nuwara Eliya", "Nuwara Eliya", "Central", 6.95, 80.789),
            city("Ampara", "Ampara", "Eastern", 7.291, 81.672),
            city("Batticaloa", "Batticaloa", "Eastern", 7.717, 81.7),
            city("Trincomalee", "Trincomalee", "Eastern", 8.587, 81.215),
            city("Anuradhapura", "Anuradhapura", "North Central", 8.311, 80.404),
            city("Polonnaruwa", "Polonnaruwa", "North Central", 7.94, 81.019),
            city("Kurunegala", "Kurunegala", "North Western", 7.486, 80.365),
            city("Puttalam", "Puttalam", "North Western", 8.036, 79.828),
            city("Jaffna", "Jaffna", "Northern", 9.661, 80.025),
            city("Kilinochchi", "Kilinochchi", "Northern", 9.381, 80.377),
            city("Mannar", "Mannar", "Northern", 8.981, 79.904),
            city("Mullaitivu", "Mullaitivu", "Northern", 9.267, 80.814),
            city("Vavuniya", "Vavuniya", "Northern", 8.754, 80.498),
            city("Kegalle", "Kegalle", "Sabaragamuwa", 7.251, 80.346),
            city("Ratnapura", "Ratnapura", "Sabaragamuwa", 6.683, 80.399),
            city("Galle", "Galle", "Southern", 6.033, 80.217),
            city("Hambantota", "Hambantota", "Southern", 6.124, 81.119),
            city("Matara", "Matara", "Southern", 5.955, 80.549),
            city("Badulla", "Badulla", "Uva", 6.993, 81.055),
            city("Monaragala", "Monaragala", "Uva", 6.873, 81.351),
            city("Colombo", "Colombo", "Western", 6.9271, 79.8612),
            city("Gampaha", "Gampaha", "Western", 7.091, 79.999),
            city("Kalutara", "Kalutara", "Western", 6.585, 79.961)
    ));

    private SriLankaCities() {
    }

    public static List<City> majorCities() {
        return CITIES;
    }

    private static City city(String name, String district, String province, double latitude, double longitude) {
        return new City(name, district, province, latitude, longitude);
    }

    private static List<City> sort(List<City> cities) {
        List<City> ordered = new ArrayList<>(cities);
        ordered.sort(Comparator
                .comparingInt((City city) -> provinceRank(city.province()))
                .thenComparing(City::district)
                .thenComparing(City::name));
        return List.copyOf(ordered);
    }

    private static int provinceRank(String province) {
        int index = PROVINCES.indexOf(province);
        return index < 0 ? PROVINCES.size() : index;
    }
}
