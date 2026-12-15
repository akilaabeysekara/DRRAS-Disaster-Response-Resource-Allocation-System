package lk.ijse.drras.service.assistant.impl;

import lk.ijse.drras.dto.assistant.ChatRequest;
import lk.ijse.drras.service.assistant.OpenAIService;
import org.springframework.stereotype.Service;

@Service
public class OpenAIServiceImpl implements OpenAIService {

    static final String DEFAULT_REPLY =
            "This assistant does not report live operations from keywords. "
                    + "Use decision support for an answer grounded in recorded data. "
                    + "Nothing is reserved or allocated from chat.";

    @Override
    public String askAI(ChatRequest request) {
        return DEFAULT_REPLY;
    }
}
