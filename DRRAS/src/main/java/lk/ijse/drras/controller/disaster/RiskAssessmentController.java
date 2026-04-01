package lk.ijse.drras.controller.disaster;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lk.ijse.drras.dto.disaster.riskassessment.*;
import lk.ijse.drras.service.disaster.RiskAssessmentService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/risk-assessments")
@RequiredArgsConstructor
public class RiskAssessmentController {

    private final RiskAssessmentService service;

    //Create risk assessment
    @PostMapping
    public RiskAssessmentResponseDTO create(
            @Valid @RequestBody RiskAssessmentCreateDTO dto
    ) {
        return service.createRiskAssessment(dto);
    }

    //Update risk assessment
    @PutMapping
    public RiskAssessmentResponseDTO update(
            @Valid @RequestBody RiskAssessmentUpdateDTO dto
    ) {
        return service.updateRiskAssessment(dto);
    }

    //Get single assessment
    @GetMapping("/{id}")
    public RiskAssessmentResponseDTO getById(
            @PathVariable String id
    ) {
        return service.getRiskAssessment(id);
    }

    //Get all assessments
    @GetMapping
    public List<RiskAssessmentResponseDTO> getAll() {
        return service.getAllRiskAssessments();
    }

    //Delete assessment
    @DeleteMapping("/{id}")
    public void delete(
            @PathVariable String id
    ) {
        service.deleteRiskAssessment(id);
    }
}