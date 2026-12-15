package lk.ijse.drras.service.assistant.impl;

import lk.ijse.drras.dto.assistant.PublicGuidanceDTO;
import lk.ijse.drras.service.assistant.AIChatService;
import lk.ijse.drras.service.assistant.DecisionSupportService;
import lk.ijse.drras.service.assistant.ModelNarrator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AIChatServiceImpl implements AIChatService {

    static final String FALLBACK =
            "A narrated explanation is not available. No DRRAS record was changed.";

    private final DecisionSupportService decisionSupportService;
    private final ModelNarrator modelNarrator;

    @Override
    public String chat(String message, String authorizationHeader) {
        PublicGuidanceDTO guidance = decisionSupportService.publicGuidance(message);
        String explanation = guidance == null || guidance.getFallbackExplanation() == null
                || guidance.getFallbackExplanation().isBlank()
                ? FALLBACK
                : guidance.getFallbackExplanation();
        if (!modelNarrator.configured()) {
            return explanation;
        }
        String narrated = modelNarrator.narrate(guidance.getFactBrief(), message);
        if (narrated == null || narrated.isBlank() || same(narrated, guidance.getRecordedAnswer())) {
            return explanation;
        }
        return narrated.trim();
    }

    static boolean same(String left, String right) {
        return normalize(left).equals(normalize(right));
    }

    private static String normalize(String value) {
        return value == null ? "" : value.replaceAll("\\s+", " ").trim();
    }
}
