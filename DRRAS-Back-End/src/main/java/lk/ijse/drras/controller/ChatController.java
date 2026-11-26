package lk.ijse.drras.controller;

import lk.ijse.drras.dto.ChatRequest;
import lk.ijse.drras.service.OpenAIService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/chat")
@RequiredArgsConstructor
public class ChatController {

    private final OpenAIService openAIService;

    private static final String EMPTY_REPLY =
            "I am the DRRAS disaster assistant. You can ask about alerts, disaster zones, shelters, rescue requests, weather, or donations.";

    @PostMapping("/message")
    public Map<String,String> chat(@RequestBody ChatRequest request){

        String response = openAIService.askAI(request);
        if (response == null || response.isBlank()) {
            response = EMPTY_REPLY;
        }

        return Map.of(
                "response", response
        );
    }

}