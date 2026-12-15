package lk.ijse.drras.controller.assistant;

import jakarta.validation.Valid;
import lk.ijse.drras.dto.assistant.ChatRequest;
import lk.ijse.drras.dto.assistant.PublicGuidanceDTO;
import lk.ijse.drras.service.assistant.DecisionSupportService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/chat")
@RequiredArgsConstructor
public class ChatController {

    private final DecisionSupportService decisionSupportService;

    private static final String EMPTY_REPLY =
            "This assistant does not report live operations without recorded decision-support data. No record was changed.";

    @PostMapping("/message")
    public Map<String, String> chat(@Valid @RequestBody ChatRequest request) {
        String message = request == null ? null : request.getMessage();
        PublicGuidanceDTO guidance = decisionSupportService.publicGuidance(message);
        String response = guidance == null || guidance.getRecordedAnswer() == null || guidance.getRecordedAnswer().isBlank()
                ? EMPTY_REPLY
                : guidance.getRecordedAnswer();
        return Map.of("response", response);
    }
}
