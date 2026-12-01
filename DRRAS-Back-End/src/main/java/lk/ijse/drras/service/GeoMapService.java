package lk.ijse.drras.service;

import lk.ijse.drras.dto.DisasterMapMarkerDTO;
import lk.ijse.drras.dto.InventoryMapMarkerDTO;
import lk.ijse.drras.dto.LocationMapMarkerDTO;
import lk.ijse.drras.dto.ShelterMapMarkerDTO;
import lk.ijse.drras.dto.VictimMapMarkerDTO;
import lk.ijse.drras.dto.WeatherMapMarkerDTO;
import lk.ijse.drras.dto.ZoneMapMarkerDTO;
import lk.ijse.drras.service.geo.GeoQuery;

import java.util.List;

public interface GeoMapService {

    List<VictimMapMarkerDTO> victims(GeoQuery query);

    List<ZoneMapMarkerDTO> zones(GeoQuery query);

    List<DisasterMapMarkerDTO> disasters(GeoQuery query);

    List<ShelterMapMarkerDTO> shelters(GeoQuery query, Integer people);

    List<InventoryMapMarkerDTO> inventory(GeoQuery query);

    List<WeatherMapMarkerDTO> weather(GeoQuery query);

    List<LocationMapMarkerDTO> locations(GeoQuery query);
}
