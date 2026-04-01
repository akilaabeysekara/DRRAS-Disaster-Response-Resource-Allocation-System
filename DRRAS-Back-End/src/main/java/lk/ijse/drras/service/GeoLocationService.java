package lk.ijse.drras.service;

import lk.ijse.drras.dto.GeoLocationDTO;

import java.util.List;

public interface GeoLocationService {

    GeoLocationDTO createGeoLocation(GeoLocationDTO dto);

    GeoLocationDTO updateGeoLocation(String id, GeoLocationDTO dto);

    GeoLocationDTO getGeoLocationById(String id);

    List<GeoLocationDTO> getAllGeoLocations();

    void deleteGeoLocation(String id);
}