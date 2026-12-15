package lk.ijse.drras.controller.assistant;

import jakarta.validation.Valid;
import lk.ijse.drras.dto.assistant.AIChatRequestDTO;
import lk.ijse.drras.dto.assistant.AIChatResponseDTO;
import lk.ijse.drras.service.assistant.AIChatService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/ai")
@RequiredArgsConstructor
public class AIChatController {


    private final AIChatService aiChatService;


    // AI CHAT

    @PostMapping("/chat")
    public ResponseEntity<AIChatResponseDTO> chat(
            @Valid @RequestBody AIChatRequestDTO request,

            @RequestHeader(
                    value = "Authorization",
                    required = false
            )
            String authorizationHeader
    ) {


        String response =
                aiChatService.chat(
                        request.getMessage(),
                        authorizationHeader
                );


        return ResponseEntity.ok(
                new AIChatResponseDTO(response)
        );
    }
}