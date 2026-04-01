package lk.ijse.drras.controller;

import jakarta.validation.Valid;
import lk.ijse.drras.dto.DamageReportDTO;
import lk.ijse.drras.service.DamageReportService;
import lk.ijse.drras.util.APIResponse;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/damage-reports")
@CrossOrigin
@RequiredArgsConstructor
public class DamageReportController {

    private final DamageReportService damageReportService;

    //Create damage report
    @PostMapping
    public ResponseEntity<APIResponse<DamageReportDTO>> createDamageReport(@Valid @RequestBody DamageReportDTO dto) {

        DamageReportDTO createdDamageReport = damageReportService.createDamageReport(dto);

        return ResponseEntity.ok(
                new APIResponse<>(
                        HttpStatus.OK.value(),
                        "Damage report created successfully",
                        createdDamageReport
                )
        );
    }

    //Update damage report
    @PutMapping("/{id}")
    public ResponseEntity<APIResponse<DamageReportDTO>> updateDamageReport(
            @PathVariable String id,
            @Valid @RequestBody DamageReportDTO dto) {

        DamageReportDTO updatedDamageReport = damageReportService.updateDamageReport(id, dto);

        return ResponseEntity.ok(
                new APIResponse<>(
                        HttpStatus.OK.value(),
                        "Damage report updated successfully",
                        updatedDamageReport
                )
        );
    }

    //Get damage report by id
    @GetMapping("/{id}")
    public ResponseEntity<APIResponse<DamageReportDTO>> getDamageReportById(@PathVariable String id) {

        DamageReportDTO damageReport = damageReportService.getDamageReportById(id);

        return ResponseEntity.ok(
                new APIResponse<>(
                        HttpStatus.OK.value(),
                        "Damage report retrieved successfully",
                        damageReport
                )
        );
    }

    //Get all damage reports
    @GetMapping
    public ResponseEntity<APIResponse<List<DamageReportDTO>>> getAllDamageReports() {

        List<DamageReportDTO> damageReports = damageReportService.getAllDamageReports();

        return ResponseEntity.ok(
                new APIResponse<>(
                        HttpStatus.OK.value(),
                        "Damage reports retrieved successfully",
                        damageReports
                )
        );
    }

    //Delete damage report
    @DeleteMapping("/{id}")
    public ResponseEntity<APIResponse<Object>> deleteDamageReport(@PathVariable String id) {

        damageReportService.deleteDamageReport(id);

        return ResponseEntity.ok(
                new APIResponse<>(
                        HttpStatus.OK.value(),
                        "Damage report deleted successfully",
                        null
                )
        );
    }
}