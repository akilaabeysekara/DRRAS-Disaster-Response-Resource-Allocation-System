package lk.ijse.drras.controller.assistant;

import jakarta.validation.Valid;
import lk.ijse.drras.dto.assistant.AIChatRequestDTO;
import lk.ijse.drras.dto.assistant.AllocationAdviceDTO;
import lk.ijse.drras.dto.assistant.AssistantAnswerDTO;
import lk.ijse.drras.dto.assistant.PriorityRecommendationDTO;
import lk.ijse.drras.dto.assistant.RiskAssessmentDTO;
import lk.ijse.drras.dto.assistant.ShortageReportDTO;
import lk.ijse.drras.service.assistant.DecisionSupportService;
import lk.ijse.drras.util.APIResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/decision-support")
@RequiredArgsConstructor
public class DecisionSupportController {

    private final DecisionSupportService decisionSupportService;

    @GetMapping("/risks")
    public ResponseEntity<APIResponse<List<RiskAssessmentDTO>>> risks(
            @RequestParam(required = false) String disasterEventId,
            @RequestParam(required = false) String minimumLevel
    ) {
        List<RiskAssessmentDTO> data = decisionSupportService.risks(disasterEventId, minimumLevel);
        return ok("Advisory risk assessment", data == null ? List.of() : data);
    }

    @GetMapping("/priorities")
    public ResponseEntity<APIResponse<List<PriorityRecommendationDTO>>> priorities(
            @RequestParam(required = false) String disasterEventId,
            @RequestParam(required = false) Integer limit
    ) {
        List<PriorityRecommendationDTO> data = decisionSupportService.priorities(disasterEventId, limit);
        return ok("Advisory priority order", data == null ? List.of() : data);
    }

    @GetMapping("/shortages")
    public ResponseEntity<APIResponse<ShortageReportDTO>> shortages(
            @RequestParam(required = false) String disasterEventId,
            @RequestParam(required = false) Integer threshold
    ) {
        ShortageReportDTO data = decisionSupportService.shortages(disasterEventId, threshold);
        if (data == null) {
            data = new ShortageReportDTO(List.of(), List.of());
        }
        return ok("Advisory shortage hints", data);
    }

    @GetMapping("/allocations")
    public ResponseEntity<APIResponse<AllocationAdviceDTO>> allocations(
            @RequestParam String victimRequestId,
            @RequestParam(required = false) Double radiusKm
    ) {
        AllocationAdviceDTO data = decisionSupportService.allocations(victimRequestId, radiusKm);
        if (data == null) {
            data = new AllocationAdviceDTO();
        }
        return ok("Advisory allocation suggestions", data);
    }

    @PostMapping("/assist")
    public ResponseEntity<APIResponse<AssistantAnswerDTO>> assist(@Valid @RequestBody AIChatRequestDTO request) {
        AssistantAnswerDTO data = decisionSupportService.assist(request.getMessage());
        if (data == null) {
            data = new AssistantAnswerDTO(
                    "Recorded decision-support data is not available. Nothing was reserved or allocated.",
                    List.of(),
                    true,
                    false
            );
        }
        data.setNarratedByModel(false);
        return ok("Advisory decision support", data);
    }

    private static <T> ResponseEntity<APIResponse<T>> ok(String message, T data) {
        return ResponseEntity.ok(new APIResponse<>(HttpStatus.OK.value(), message, data));
    }
}
