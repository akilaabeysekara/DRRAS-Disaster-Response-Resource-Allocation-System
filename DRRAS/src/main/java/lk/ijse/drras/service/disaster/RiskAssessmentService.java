package lk.ijse.drras.service.disaster;

import lk.ijse.drras.dto.disaster.riskassessment.*;

import java.util.List;

public interface RiskAssessmentService {

    //Create new risk assessment
    RiskAssessmentResponseDTO createRiskAssessment(RiskAssessmentCreateDTO dto);

    //Update existing assessment
    RiskAssessmentResponseDTO updateRiskAssessment(RiskAssessmentUpdateDTO dto);

    //Get single assessment
    RiskAssessmentResponseDTO getRiskAssessment(String id);

    //Get all assessments
    List<RiskAssessmentResponseDTO> getAllRiskAssessments();

    //Delete assessment
    void deleteRiskAssessment(String id);
}