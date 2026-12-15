package lk.ijse.drras.service.geo;

import lk.ijse.drras.dto.geo.GeoLocationDTO;
import lk.ijse.drras.dto.geo.GeoLocationEventDTO;

import java.util.List;
import java.util.UUID;

public interface GeoLocationService {

    GeoLocationDTO createGeoLocation(GeoLocationDTO dto);

    GeoLocationDTO updateGeoLocation(UUID id, GeoLocationDTO dto);

    GeoLocationDTO getGeoLocationById(UUID id);

    List<GeoLocationEventDTO> getEvents(UUID id);

    List<GeoLocationDTO> getAllGeoLocations();

    void deleteGeoLocation(UUID id);
}