package lk.ijse.drras.controller;

import lk.ijse.drras.dto.ChatRequest;
import lk.ijse.drras.service.OpenAIService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/chat")
@RequiredArgsConstructor
@CrossOrigin
public class ChatController {

    private final OpenAIService openAIService;

    @PostMapping("/message")
    public Map<String,String> chat(@RequestBody ChatRequest request){

        String response = openAIService.askAI(request);

        return Map.of(
                "response", response
        );
    }

}