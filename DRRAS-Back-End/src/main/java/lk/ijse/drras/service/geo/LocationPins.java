package lk.ijse.drras.service.geo;

import lk.ijse.drras.entity.geo.GeoLocation;
import lk.ijse.drras.exception.CustomException;
import lk.ijse.drras.repository.geo.GeoLocationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class LocationPins {

    private final GeoLocationRepository geoLocationRepository;

    public GeoLocation fork(Double latitude, Double longitude, String address, String district, String province) {
        GeoLocationServiceImpl.requireCoordinate(latitude, longitude);
        GeoLocation pin = new GeoLocation();
        pin.setLatitude(latitude);
        pin.setLongitude(longitude);
        pin.setAddress(require(address, "Address is required", 255));
        pin.setDistrict(require(district, "District is required", 100));
        pin.setProvince(require(province, "Province is required", 100));
        return geoLocationRepository.save(pin);
    }

    public static boolean hasInlinePin(Double latitude, Double longitude, String address, String district, String province) {
        return latitude != null || longitude != null || hasText(address) || hasText(district) || hasText(province);
    }

    private static String require(String value, String message, int maxLength) {
        if (value == null || value.isBlank()) {
            throw new CustomException(message);
        }
        String trimmed = value.trim();
        if (trimmed.length() > maxLength) {
            throw new CustomException("Location text is too long");
        }
        return trimmed;
    }

    private static boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
