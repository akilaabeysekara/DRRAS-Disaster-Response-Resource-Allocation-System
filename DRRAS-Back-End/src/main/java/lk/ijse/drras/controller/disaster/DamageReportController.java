package lk.ijse.drras.controller.disaster;
import lk.ijse.drras.controller.Pages;
import lk.ijse.drras.controller.StaffView;


import jakarta.validation.Valid;
import lk.ijse.drras.dto.disaster.DamageReportDTO;
import lk.ijse.drras.dto.disaster.PublicDamageReportDTO;
import lk.ijse.drras.service.disaster.DamageReportService;
import lk.ijse.drras.util.APIResponse;
import lk.ijse.drras.util.SortFields;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/damage-reports")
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
            @PathVariable UUID id,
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
    public ResponseEntity<APIResponse<?>> getDamageReportById(@PathVariable UUID id) {

        return ResponseEntity.ok(
                new APIResponse<>(
                        HttpStatus.OK.value(),
                        "Damage report retrieved successfully",
                        StaffView.one(damageReportService.getDamageReportById(id), PublicDamageReportDTO::from)
                )
        );
    }

    //Get all damage reports
    @GetMapping
    public ResponseEntity<APIResponse<?>> getAllDamageReports(
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size,
            @RequestParam(required = false) String sort) {

        return ResponseEntity.ok(
                new APIResponse<>(
                        HttpStatus.OK.value(),
                        "Damage reports retrieved successfully",
                        StaffView.redact(Pages.list(page, size, sort, SortFields.DAMAGE, SortFields.ID,
                                damageReportService::getAllDamageReports,
                                damageReportService::pageDamageReports), PublicDamageReportDTO::from)
                )
        );
    }

    //Delete damage report
    @DeleteMapping("/{id}")
    public ResponseEntity<APIResponse<Object>> deleteDamageReport(@PathVariable UUID id) {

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