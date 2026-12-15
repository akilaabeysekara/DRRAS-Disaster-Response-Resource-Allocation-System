package lk.ijse.drras.service.assistant;

import lk.ijse.drras.dto.assistant.ChatRequest;

public interface OpenAIService {

    String askAI(ChatRequest request);

}