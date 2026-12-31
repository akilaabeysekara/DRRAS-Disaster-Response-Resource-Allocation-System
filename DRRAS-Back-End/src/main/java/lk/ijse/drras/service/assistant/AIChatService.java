package lk.ijse.drras.service.assistant;

import lk.ijse.drras.dto.assistant.AIChatResponseDTO;

public interface AIChatService {

    AIChatResponseDTO chat(String message, String authorizationHeader);
}
