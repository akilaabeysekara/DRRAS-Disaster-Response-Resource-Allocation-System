package lk.ijse.drras.controller.disaster;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lk.ijse.drras.dto.disaster.damagereport.*;
import lk.ijse.drras.service.disaster.DamageReportService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/damage-reports")
@RequiredArgsConstructor
public class DamageReportController {

    private final DamageReportService service;

    //Create damage report
    @PostMapping
    public DamageReportResponseDTO create(
            @Valid @RequestBody DamageReportCreateDTO dto
    ) {
        return service.createDamageReport(dto);
    }

    //Update damage report
    @PutMapping("/{id}")
    public DamageReportResponseDTO update(
            @PathVariable String id,
            @Valid @RequestBody DamageReportUpdateDTO dto
    ) {
        return service.updateDamageReport(id, dto);
    }

    //Get report by id
    @GetMapping("/{id}")
    public DamageReportResponseDTO get(
            @PathVariable String id
    ) {
        return service.getDamageReport(id);
    }

    //Get all reports
    @GetMapping
    public List<DamageReportResponseDTO> getAll() {
        return service.getAllDamageReports();
    }

    //Delete report
    @DeleteMapping("/{id}")
    public void delete(
            @PathVariable String id
    ) {
        service.deleteDamageReport(id);
    }
}