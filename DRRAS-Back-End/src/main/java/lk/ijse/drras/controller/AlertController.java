package lk.ijse.drras.controller;

import jakarta.validation.Valid;
import lk.ijse.drras.dto.AlertDTO;
import lk.ijse.drras.service.AlertService;
import lk.ijse.drras.util.APIResponse;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/alerts")
@RequiredArgsConstructor
public class AlertController {

    private final AlertService alertService;

    //Create alert
    @PostMapping
    public ResponseEntity<APIResponse<AlertDTO>> createAlert(@Valid @RequestBody AlertDTO dto) {

        AlertDTO createdAlert = alertService.createAlert(dto);

        return ResponseEntity.ok(
                new APIResponse<>(
                        HttpStatus.OK.value(),
                        "Alert created successfully",
                        createdAlert
                )
        );
    }

    //Update alert
    @PutMapping("/{id}")
    public ResponseEntity<APIResponse<AlertDTO>> updateAlert(
            @PathVariable UUID id,
            @Valid @RequestBody AlertDTO dto) {

        AlertDTO updatedAlert = alertService.updateAlert(id, dto);

        return ResponseEntity.ok(
                new APIResponse<>(
                        HttpStatus.OK.value(),
                        "Alert updated successfully",
                        updatedAlert
                )
        );
    }

    //Get alert by id
    @GetMapping("/{id}")
    public ResponseEntity<APIResponse<AlertDTO>> getAlertById(@PathVariable UUID id) {

        AlertDTO alert = alertService.getAlertById(id);

        return ResponseEntity.ok(
                new APIResponse<>(
                        HttpStatus.OK.value(),
                        "Alert retrieved successfully",
                        alert
                )
        );
    }

    //Get all alerts
    @GetMapping
    public ResponseEntity<APIResponse<List<AlertDTO>>> getAllAlerts() {

        List<AlertDTO> alerts = alertService.getAllAlerts();

        return ResponseEntity.ok(
                new APIResponse<>(
                        HttpStatus.OK.value(),
                        "Alerts retrieved successfully",
                        alerts
                )
        );
    }

    //Get active alerts
    @GetMapping("/active")
    public ResponseEntity<APIResponse<List<AlertDTO>>> getActiveAlerts() {

        List<AlertDTO> activeAlerts = alertService.getActiveAlerts();

        return ResponseEntity.ok(
                new APIResponse<>(
                        HttpStatus.OK.value(),
                        "Active alerts retrieved successfully",
                        activeAlerts
                )
        );
    }

    //Delete alert
    @DeleteMapping("/{id}")
    public ResponseEntity<APIResponse<Object>> deleteAlert(@PathVariable UUID id) {

        alertService.deleteAlert(id);

        return ResponseEntity.ok(
                new APIResponse<>(
                        HttpStatus.OK.value(),
                        "Alert deleted successfully",
                        null
                )
        );
    }
}