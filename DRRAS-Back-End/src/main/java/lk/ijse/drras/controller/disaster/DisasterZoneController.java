package lk.ijse.drras.controller.disaster;
import lk.ijse.drras.controller.Pages;


import jakarta.validation.Valid;
import lk.ijse.drras.dto.disaster.DisasterZoneDTO;
import lk.ijse.drras.dto.disaster.RiskOverrideDTO;
import lk.ijse.drras.dto.disaster.ZoneRiskEventDTO;
import lk.ijse.drras.service.disaster.DisasterZoneService;
import lk.ijse.drras.util.APIResponse;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;
import org.springframework.web.bind.annotation.RequestParam;
import lk.ijse.drras.util.SortFields;

@RestController
@RequestMapping("/api/v1/disaster-zones")
@RequiredArgsConstructor
public class                                                                                                                                                                                              DisasterZoneController {

    private final DisasterZoneService disasterZoneService;

    //Create disaster zone
    @PostMapping
    public ResponseEntity<APIResponse<DisasterZoneDTO>> createDisasterZone(@Valid @RequestBody DisasterZoneDTO dto) {

        DisasterZoneDTO createdDisasterZone = disasterZoneService.createDisasterZone(dto);

        return ResponseEntity.ok(
                new APIResponse<>(
                        HttpStatus.OK.value(),
                        "Disaster zone created successfully",
                        createdDisasterZone
                )
        );
    }

    //Update disaster zone
    @PutMapping("/{id}")
    public ResponseEntity<APIResponse<DisasterZoneDTO>> updateDisasterZone(
            @PathVariable UUID id,
            @Valid @RequestBody DisasterZoneDTO dto) {

        DisasterZoneDTO updatedDisasterZone = disasterZoneService.updateDisasterZone(id, dto);

        return ResponseEntity.ok(
                new APIResponse<>(
                        HttpStatus.OK.value(),
                        "Disaster zone updated successfully",
                        updatedDisasterZone
                )
        );
    }

    @PostMapping("/{id}/risk-overrides")
    public ResponseEntity<APIResponse<ZoneRiskEventDTO>> overrideRisk(
            @PathVariable UUID id,
            @Valid @RequestBody RiskOverrideDTO dto) {
        return ResponseEntity.ok(new APIResponse<>(
                HttpStatus.OK.value(),
                "Risk override recorded successfully",
                disasterZoneService.overrideRisk(id, dto)
        ));
    }

    @PostMapping("/{id}/risk-recalculations")
    public ResponseEntity<APIResponse<ZoneRiskEventDTO>> recalculateRisk(@PathVariable UUID id) {
        return ResponseEntity.ok(new APIResponse<>(
                HttpStatus.OK.value(),
                "Risk recalculated successfully",
                disasterZoneService.recalculateRisk(id)
        ));
    }

    @GetMapping("/{id}/risk-history")
    public ResponseEntity<APIResponse<List<ZoneRiskEventDTO>>> riskHistory(@PathVariable UUID id) {
        return ResponseEntity.ok(new APIResponse<>(
                HttpStatus.OK.value(),
                "Risk history retrieved successfully",
                disasterZoneService.getRiskHistory(id)
        ));
    }

    @GetMapping("/high-risk")
    public ResponseEntity<APIResponse<?>> getHighRiskZones(
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size,
            @RequestParam(required = false) String sort) {
        return ResponseEntity.ok(new APIResponse<>(
                HttpStatus.OK.value(),
                "High-risk disaster zones retrieved successfully",
                Pages.fixed(page, size, sort, disasterZoneService::getHighRiskZones)
        ));
    }

    //Get disaster zone by id
    @GetMapping("/{id}")
    public ResponseEntity<APIResponse<DisasterZoneDTO>> getDisasterZoneById(@PathVariable UUID id) {

        DisasterZoneDTO disasterZone = disasterZoneService.getDisasterZoneById(id);

        return ResponseEntity.ok(
                new APIResponse<>(
                        HttpStatus.OK.value(),
                        "Disaster zone retrieved successfully",
                        disasterZone
                )
        );
    }

    //Get all disaster zones
    @GetMapping
    public ResponseEntity<APIResponse<?>> getAllDisasterZones(
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size,
            @RequestParam(required = false) String sort) {
        return ResponseEntity.ok(new APIResponse<>(
                HttpStatus.OK.value(),
                "Disaster zones retrieved successfully",
                Pages.list(page, size, sort, SortFields.DISASTER_ZONE, SortFields.ID,
                        disasterZoneService::getAllDisasterZones,
                        disasterZoneService::pageDisasterZones)
        ));
    }

    //Get active disaster zones
    @GetMapping("/active")
    public ResponseEntity<APIResponse<?>> getActiveDisasterZones(
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size,
            @RequestParam(required = false) String sort) {
        return ResponseEntity.ok(new APIResponse<>(
                HttpStatus.OK.value(),
                "Active disaster zones retrieved successfully",
                Pages.list(page, size, sort, SortFields.DISASTER_ZONE, SortFields.ID,
                        disasterZoneService::getActiveDisasterZones,
                        disasterZoneService::pageActiveDisasterZones)
        ));
    }

    //Delete disaster zone
    @DeleteMapping("/{id}")
    public ResponseEntity<APIResponse<Object>> deleteDisasterZone(@PathVariable UUID id) {

        disasterZoneService.deleteDisasterZone(id);

        return ResponseEntity.ok(
                new APIResponse<>(
                        HttpStatus.OK.value(),
                        "Disaster zone deleted successfully",
                        null
                )
        );
    }
}