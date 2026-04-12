package lk.ijse.drras.service;

import lk.ijse.drras.dto.ChatRequest;

public interface OpenAIService {

    String askAI(ChatRequest request);

}