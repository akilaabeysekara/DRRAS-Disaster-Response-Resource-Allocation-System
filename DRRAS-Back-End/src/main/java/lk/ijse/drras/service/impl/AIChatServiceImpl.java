package lk.ijse.drras.service.impl;

import lk.ijse.drras.dto.AssistantAnswerDTO;
import lk.ijse.drras.service.AIChatService;
import lk.ijse.drras.service.DecisionSupportService;
import lk.ijse.drras.service.ModelNarrator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AIChatServiceImpl implements AIChatService {

    static final String FALLBACK =
            "Recorded decision-support data is not available. Nothing was reserved or allocated.";

    private final DecisionSupportService decisionSupportService;
    private final ModelNarrator modelNarrator;

    @Override
    public String chat(String message, String authorizationHeader) {
        AssistantAnswerDTO advice = decisionSupportService.assist(message);
        String grounded = advice == null || advice.getAnswer() == null || advice.getAnswer().isBlank()
                ? FALLBACK
                : advice.getAnswer();
        if (!modelNarrator.configured()) {
            return grounded;
        }
        String narrated = modelNarrator.narrate(grounded, message);
        if (narrated == null || narrated.isBlank()) {
            return grounded;
        }
        return narrated;
    }
}
