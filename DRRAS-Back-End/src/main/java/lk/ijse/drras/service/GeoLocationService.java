package lk.ijse.drras.service;

import lk.ijse.drras.dto.GeoLocationDTO;
import lk.ijse.drras.dto.GeoLocationEventDTO;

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