package lk.ijse.drras.controller.geo;

import jakarta.validation.Valid;
import lk.ijse.drras.dto.geo.GeoLocationDTO;
import lk.ijse.drras.dto.geo.GeoLocationEventDTO;
import lk.ijse.drras.service.geo.GeoLocationService;
import lk.ijse.drras.util.APIResponse;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/geo-locations")
@RequiredArgsConstructor
public class GeoLocationController {

    private final GeoLocationService geoLocationService;

    //Create geo location
    @PostMapping
    public ResponseEntity<APIResponse<GeoLocationDTO>> createGeoLocation(@Valid @RequestBody GeoLocationDTO dto) {

        GeoLocationDTO createdGeoLocation = geoLocationService.createGeoLocation(dto);

        return ResponseEntity.ok(
                new APIResponse<>(
                        HttpStatus.OK.value(),
                        "Geo location created successfully",
                        createdGeoLocation
                )
        );
    }

    //Update geo location
    @PutMapping("/{id}")
    public ResponseEntity<APIResponse<GeoLocationDTO>> updateGeoLocation(
            @PathVariable UUID id,
            @Valid @RequestBody GeoLocationDTO dto) {

        GeoLocationDTO updatedGeoLocation = geoLocationService.updateGeoLocation(id, dto);

        return ResponseEntity.ok(
                new APIResponse<>(
                        HttpStatus.OK.value(),
                        "Geo location updated successfully",
                        updatedGeoLocation
                )
        );
    }

    @GetMapping("/{id}/events")
    public ResponseEntity<APIResponse<List<GeoLocationEventDTO>>> getEvents(@PathVariable UUID id) {
        return ResponseEntity.ok(new APIResponse<>(
                HttpStatus.OK.value(),
                "Geo location history retrieved successfully",
                geoLocationService.getEvents(id)
        ));
    }

    //Get geo location by id
    @GetMapping("/{id}")
    public ResponseEntity<APIResponse<GeoLocationDTO>> getGeoLocationById(@PathVariable UUID id) {

        GeoLocationDTO geoLocation = geoLocationService.getGeoLocationById(id);

        return ResponseEntity.ok(
                new APIResponse<>(
                        HttpStatus.OK.value(),
                        "Geo location retrieved successfully",
                        geoLocation
                )
        );
    }

    //Get all geo locations
    @GetMapping
    public ResponseEntity<APIResponse<List<GeoLocationDTO>>> getAllGeoLocations() {

        List<GeoLocationDTO> geoLocations = geoLocationService.getAllGeoLocations();

        return ResponseEntity.ok(
                new APIResponse<>(
                        HttpStatus.OK.value(),
                        "Geo locations retrieved successfully",
                        geoLocations
                )
        );
    }

    //Delete geo location
    @DeleteMapping("/{id}")
    public ResponseEntity<APIResponse<Object>> deleteGeoLocation(@PathVariable UUID id) {

        geoLocationService.deleteGeoLocation(id);

        return ResponseEntity.ok(
                new APIResponse<>(
                        HttpStatus.OK.value(),
                        "Geo location deleted successfully",
                        null
                )
        );
    }
}
