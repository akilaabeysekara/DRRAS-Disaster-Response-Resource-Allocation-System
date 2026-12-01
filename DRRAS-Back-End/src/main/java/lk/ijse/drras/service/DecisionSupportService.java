package lk.ijse.drras.service;

import lk.ijse.drras.dto.AllocationAdviceDTO;
import lk.ijse.drras.dto.AssistantAnswerDTO;
import lk.ijse.drras.dto.PriorityRecommendationDTO;
import lk.ijse.drras.dto.RiskAssessmentDTO;
import lk.ijse.drras.dto.ShortageReportDTO;

import java.util.List;

/**
 * Read-only explanations of risk, priority, stock, and allocation options.
 * Implementations must not reserve stock, change a request, or create a mission.
 */
public interface DecisionSupportService {

    List<RiskAssessmentDTO> risks(String disasterEventId, String minimumLevel);

    List<PriorityRecommendationDTO> priorities(String disasterEventId, Integer limit);

    ShortageReportDTO shortages(String disasterEventId, Integer threshold);

    AllocationAdviceDTO allocations(String victimRequestId, Double radiusKm);

    AssistantAnswerDTO assist(String message);
}
