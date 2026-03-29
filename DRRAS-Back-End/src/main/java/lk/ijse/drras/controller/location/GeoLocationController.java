package lk.ijse.drras.controller.location;

import jakarta.validation.Valid;
import lk.ijse.drras.dto.location.geolocation.*;
import lk.ijse.drras.service.location.GeoLocationService;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/geolocations")
@RequiredArgsConstructor
public class GeoLocationController {

    private final GeoLocationService service;

    @PostMapping
    public GeoLocationResponseDTO createLocation(
            @Valid @RequestBody GeoLocationCreateDTO dto) {

        return service.createLocation(dto);
    }

    @GetMapping("/{id}")
    public GeoLocationResponseDTO getLocationById(@PathVariable String id) {

        return service.getLocationById(id);
    }

    @GetMapping
    public List<GeoLocationResponseDTO> getAllLocations() {

        return service.getAllLocations();
    }

    @PutMapping("/{id}")
    public GeoLocationResponseDTO updateLocation(
            @PathVariable String id,
            @Valid @RequestBody GeoLocationUpdateDTO dto) {

        return service.updateLocation(id, dto);
    }

    @DeleteMapping("/{id}")
    public void deleteLocation(@PathVariable String id) {

        service.deleteLocation(id);
    }

    @GetMapping("/district/{district}")
    public List<GeoLocationResponseDTO> getLocationsByDistrict(
            @PathVariable String district) {

        return service.getLocationsByDistrict(district);
    }
}