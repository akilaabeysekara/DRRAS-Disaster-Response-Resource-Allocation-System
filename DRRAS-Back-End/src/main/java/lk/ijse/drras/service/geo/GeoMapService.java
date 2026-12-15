package lk.ijse.drras.service.geo;

import lk.ijse.drras.dto.geo.DisasterMapMarkerDTO;
import lk.ijse.drras.dto.geo.InventoryMapMarkerDTO;
import lk.ijse.drras.dto.geo.LocationMapMarkerDTO;
import lk.ijse.drras.dto.geo.ShelterMapMarkerDTO;
import lk.ijse.drras.dto.geo.VictimMapMarkerDTO;
import lk.ijse.drras.dto.geo.WeatherMapMarkerDTO;
import lk.ijse.drras.dto.geo.ZoneMapMarkerDTO;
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
