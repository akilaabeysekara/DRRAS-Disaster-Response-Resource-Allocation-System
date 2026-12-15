package lk.ijse.drras.service.assistant;

import lk.ijse.drras.dto.assistant.AllocationAdviceDTO;
import lk.ijse.drras.dto.assistant.AssistantAnswerDTO;
import lk.ijse.drras.dto.assistant.PriorityRecommendationDTO;
import lk.ijse.drras.dto.assistant.PublicGuidanceDTO;
import lk.ijse.drras.dto.assistant.RiskAssessmentDTO;
import lk.ijse.drras.dto.assistant.ShortageReportDTO;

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

    /**
     * Public records only. Callers must not use the result to reveal staff operational data,
     * including when the current user is an officer or administrator.
     */
    PublicGuidanceDTO publicGuidance(String message);
}
