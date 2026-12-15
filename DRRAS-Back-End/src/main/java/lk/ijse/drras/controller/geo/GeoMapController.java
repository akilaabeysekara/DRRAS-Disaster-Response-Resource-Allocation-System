package lk.ijse.drras.controller.geo;

import lk.ijse.drras.dto.geo.DisasterMapMarkerDTO;
import lk.ijse.drras.dto.geo.InventoryMapMarkerDTO;
import lk.ijse.drras.dto.geo.LocationMapMarkerDTO;
import lk.ijse.drras.dto.geo.ShelterMapMarkerDTO;
import lk.ijse.drras.dto.geo.VictimMapMarkerDTO;
import lk.ijse.drras.dto.geo.WeatherMapMarkerDTO;
import lk.ijse.drras.dto.geo.ZoneMapMarkerDTO;
import lk.ijse.drras.service.geo.GeoMapService;
import lk.ijse.drras.service.geo.GeoQuery;
import lk.ijse.drras.service.geo.GeoQueryLimits;
import lk.ijse.drras.util.APIResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.EnumSet;
import java.util.List;

@RestController
@RequestMapping("/api/v1/geo-map")
@RequiredArgsConstructor
public class GeoMapController {

    private static final EnumSet<GeoQueryLimits.Filter> VICTIM_FILTERS = EnumSet.of(
            GeoQueryLimits.Filter.DISASTER,
            GeoQueryLimits.Filter.ZONE,
            GeoQueryLimits.Filter.DISTRICT,
            GeoQueryLimits.Filter.PROVINCE,
            GeoQueryLimits.Filter.STATUS
    );
    private static final EnumSet<GeoQueryLimits.Filter> ZONE_FILTERS = EnumSet.of(
            GeoQueryLimits.Filter.DISASTER,
            GeoQueryLimits.Filter.ZONE,
            GeoQueryLimits.Filter.DISTRICT,
            GeoQueryLimits.Filter.PROVINCE,
            GeoQueryLimits.Filter.RISK
    );
    private static final EnumSet<GeoQueryLimits.Filter> DISASTER_FILTERS = EnumSet.of(
            GeoQueryLimits.Filter.DISASTER,
            GeoQueryLimits.Filter.DISTRICT,
            GeoQueryLimits.Filter.PROVINCE,
            GeoQueryLimits.Filter.STATUS
    );
    private static final EnumSet<GeoQueryLimits.Filter> SHELTER_FILTERS = EnumSet.of(
            GeoQueryLimits.Filter.DISTRICT,
            GeoQueryLimits.Filter.PROVINCE,
            GeoQueryLimits.Filter.STATUS
    );
    private static final EnumSet<GeoQueryLimits.Filter> PLACE_FILTERS = EnumSet.of(
            GeoQueryLimits.Filter.DISTRICT,
            GeoQueryLimits.Filter.PROVINCE
    );

    private final GeoMapService geoMapService;

    @GetMapping("/victims")
    public ResponseEntity<APIResponse<List<VictimMapMarkerDTO>>> victims(
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size,
            @RequestParam(required = false) String disasterEventId,
            @RequestParam(required = false) String zoneId,
            @RequestParam(required = false) String district,
            @RequestParam(required = false) String province,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String riskLevel,
            @RequestParam(required = false) Double minLatitude,
            @RequestParam(required = false) Double maxLatitude,
            @RequestParam(required = false) Double minLongitude,
            @RequestParam(required = false) Double maxLongitude,
            @RequestParam(required = false) Double latitude,
            @RequestParam(required = false) Double longitude,
            @RequestParam(required = false) Double radiusKm
    ) {
        return ResponseEntity.ok(new APIResponse<>(
                HttpStatus.OK.value(),
                "Victim map retrieved successfully",
                geoMapService.victims(parse(
                        page, size, disasterEventId, zoneId, district, province, status, riskLevel,
                        minLatitude, maxLatitude, minLongitude, maxLongitude, latitude, longitude, radiusKm,
                        VICTIM_FILTERS
                ))
        ));
    }

    @GetMapping("/zones")
    public ResponseEntity<APIResponse<List<ZoneMapMarkerDTO>>> zones(
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size,
            @RequestParam(required = false) String disasterEventId,
            @RequestParam(required = false) String zoneId,
            @RequestParam(required = false) String district,
            @RequestParam(required = false) String province,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String riskLevel,
            @RequestParam(required = false) Double minLatitude,
            @RequestParam(required = false) Double maxLatitude,
            @RequestParam(required = false) Double minLongitude,
            @RequestParam(required = false) Double maxLongitude,
            @RequestParam(required = false) Double latitude,
            @RequestParam(required = false) Double longitude,
            @RequestParam(required = false) Double radiusKm
    ) {
        return layer("Risk zones retrieved successfully", geoMapService.zones(parse(
                page, size, disasterEventId, zoneId, district, province, status, riskLevel,
                minLatitude, maxLatitude, minLongitude, maxLongitude, latitude, longitude, radiusKm, ZONE_FILTERS)));
    }

    @GetMapping("/disasters")
    public ResponseEntity<APIResponse<List<DisasterMapMarkerDTO>>> disasters(
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size,
            @RequestParam(required = false) String disasterEventId,
            @RequestParam(required = false) String district,
            @RequestParam(required = false) String province,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Double minLatitude,
            @RequestParam(required = false) Double maxLatitude,
            @RequestParam(required = false) Double minLongitude,
            @RequestParam(required = false) Double maxLongitude,
            @RequestParam(required = false) Double latitude,
            @RequestParam(required = false) Double longitude,
            @RequestParam(required = false) Double radiusKm
    ) {
        return layer("Disasters retrieved successfully", geoMapService.disasters(parse(
                page, size, disasterEventId, null, district, province, status, null,
                minLatitude, maxLatitude, minLongitude, maxLongitude, latitude, longitude, radiusKm, DISASTER_FILTERS)));
    }

    @GetMapping("/shelters")
    public ResponseEntity<APIResponse<List<ShelterMapMarkerDTO>>> shelters(
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size,
            @RequestParam(required = false) String district,
            @RequestParam(required = false) String province,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Integer people,
            @RequestParam(required = false) Double minLatitude,
            @RequestParam(required = false) Double maxLatitude,
            @RequestParam(required = false) Double minLongitude,
            @RequestParam(required = false) Double maxLongitude,
            @RequestParam(required = false) Double latitude,
            @RequestParam(required = false) Double longitude,
            @RequestParam(required = false) Double radiusKm
    ) {
        return layer("Shelters retrieved successfully", geoMapService.shelters(parse(
                page, size, null, null, district, province, status, null,
                minLatitude, maxLatitude, minLongitude, maxLongitude, latitude, longitude, radiusKm, SHELTER_FILTERS), people));
    }

    @GetMapping("/inventory")
    public ResponseEntity<APIResponse<List<InventoryMapMarkerDTO>>> inventory(
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size,
            @RequestParam(required = false) String district,
            @RequestParam(required = false) String province,
            @RequestParam(required = false) Double minLatitude,
            @RequestParam(required = false) Double maxLatitude,
            @RequestParam(required = false) Double minLongitude,
            @RequestParam(required = false) Double maxLongitude,
            @RequestParam(required = false) Double latitude,
            @RequestParam(required = false) Double longitude,
            @RequestParam(required = false) Double radiusKm
    ) {
        return layer("Inventory retrieved successfully", geoMapService.inventory(parse(
                page, size, null, null, district, province, null, null,
                minLatitude, maxLatitude, minLongitude, maxLongitude, latitude, longitude, radiusKm, PLACE_FILTERS)));
    }

    @GetMapping("/weather")
    public ResponseEntity<APIResponse<List<WeatherMapMarkerDTO>>> weather(
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size,
            @RequestParam(required = false) String district,
            @RequestParam(required = false) String province,
            @RequestParam(required = false) Double minLatitude,
            @RequestParam(required = false) Double maxLatitude,
            @RequestParam(required = false) Double minLongitude,
            @RequestParam(required = false) Double maxLongitude,
            @RequestParam(required = false) Double latitude,
            @RequestParam(required = false) Double longitude,
            @RequestParam(required = false) Double radiusKm
    ) {
        return layer("Weather observations retrieved successfully", geoMapService.weather(parse(
                page, size, null, null, district, province, null, null,
                minLatitude, maxLatitude, minLongitude, maxLongitude, latitude, longitude, radiusKm, PLACE_FILTERS)));
    }

    @GetMapping("/locations")
    public ResponseEntity<APIResponse<List<LocationMapMarkerDTO>>> locations(
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size,
            @RequestParam(required = false) String district,
            @RequestParam(required = false) String province,
            @RequestParam(required = false) Double minLatitude,
            @RequestParam(required = false) Double maxLatitude,
            @RequestParam(required = false) Double minLongitude,
            @RequestParam(required = false) Double maxLongitude,
            @RequestParam(required = false) Double latitude,
            @RequestParam(required = false) Double longitude,
            @RequestParam(required = false) Double radiusKm
    ) {
        return layer("Locations retrieved successfully", geoMapService.locations(parse(
                page, size, null, null, district, province, null, null,
                minLatitude, maxLatitude, minLongitude, maxLongitude, latitude, longitude, radiusKm, PLACE_FILTERS)));
    }

    private static GeoQuery parse(
            Integer page, Integer size, String disasterEventId, String zoneId, String district, String province,
            String status, String riskLevel, Double minLatitude, Double maxLatitude, Double minLongitude,
            Double maxLongitude, Double latitude, Double longitude, Double radiusKm,
            EnumSet<GeoQueryLimits.Filter> filters
    ) {
        return GeoQueryLimits.parse(
                page, size, disasterEventId, zoneId, district, province, status, riskLevel,
                minLatitude, maxLatitude, minLongitude, maxLongitude, latitude, longitude, radiusKm, filters);
    }

    private static <T> ResponseEntity<APIResponse<T>> layer(String message, T data) {
        return ResponseEntity.ok(new APIResponse<>(HttpStatus.OK.value(), message, data));
    }
}
