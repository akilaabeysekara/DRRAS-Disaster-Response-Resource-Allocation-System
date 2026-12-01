package lk.ijse.drras.controller;

import lk.ijse.drras.dto.AssistantAnswerDTO;
import lk.ijse.drras.dto.ChatRequest;
import lk.ijse.drras.service.DecisionSupportService;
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
            "This assistant does not report live operations without recorded decision-support data. Nothing was reserved or allocated.";

    @PostMapping("/message")
    public Map<String, String> chat(@RequestBody ChatRequest request) {
        String message = request == null ? null : request.getMessage();
        AssistantAnswerDTO answer = decisionSupportService.assist(message);
        String response = answer == null || answer.getAnswer() == null || answer.getAnswer().isBlank()
                ? EMPTY_REPLY
                : answer.getAnswer();
        return Map.of("response", response);
    }
}
