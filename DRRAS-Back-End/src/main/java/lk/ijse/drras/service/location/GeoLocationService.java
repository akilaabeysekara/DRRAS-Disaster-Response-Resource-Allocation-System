package lk.ijse.drras.service.location;

import lk.ijse.drras.dto.location.geolocation.*;

import java.util.List;

public interface GeoLocationService {

    GeoLocationResponseDTO createLocation(GeoLocationCreateDTO dto);

    GeoLocationResponseDTO getLocationById(String id);

    List<GeoLocationResponseDTO> getAllLocations();

    GeoLocationResponseDTO updateLocation(String id, GeoLocationUpdateDTO dto);

    void deleteLocation(String id);

    List<GeoLocationResponseDTO> getLocationsByDistrict(String district);

}