package lk.ijse.drras.service.assistant.impl;

import lk.ijse.drras.dto.assistant.AIChatResponseDTO;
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
    static final String GREETING_REPLY =
            "Hello! Welcome to DRRAS. I'm here to help you with disaster information, risk assessments, shelters and safety guidance. What would you like to know?";
    static final String CLARIFY_REPLY =
            "I'm happy to help! Could you describe what information or assistance you need? You can ask about disaster risks, affected areas, shelters or safety precautions.";
    static final String ACKNOWLEDGEMENT_REPLY =
            "You're welcome! Feel free to ask if you need any more information.";
    static final String GENERAL_REPLY =
            "I can help with recorded disaster risks, districts, shelters, and safety precautions. Ask about a place, a risk level, a shelter, or what to do in an emergency.";

    private final DecisionSupportService decisionSupportService;
    private final ModelNarrator modelNarrator;

    @Override
    public AIChatResponseDTO chat(String message, String authorizationHeader) {
        String conversational = conversationalReply(AssistantQuestion.parse(message));
        if (conversational != null) {
            return new AIChatResponseDTO(conversational, false, false);
        }
        PublicGuidanceDTO guidance = decisionSupportService.publicGuidance(message);
        String explanation = guidance == null || guidance.getFallbackExplanation() == null
                || guidance.getFallbackExplanation().isBlank()
                ? FALLBACK
                : guidance.getFallbackExplanation();
        if (!modelNarrator.configured()) {
            return new AIChatResponseDTO(explanation, false, true);
        }
        String narrated = modelNarrator.narrate(guidance.getFactBrief(), message);
        if (narrated == null || narrated.isBlank() || same(narrated, guidance.getRecordedAnswer())) {
            return new AIChatResponseDTO(explanation, false, true);
        }
        return new AIChatResponseDTO(narrated.trim(), true, false);
    }

    static String conversationalReply(AssistantQuestion question) {
        if (question == null) {
            return CLARIFY_REPLY;
        }
        return switch (question.kind) {
            case GREETING -> GREETING_REPLY;
            case ACKNOWLEDGEMENT -> ACKNOWLEDGEMENT_REPLY;
            case CLARIFY -> CLARIFY_REPLY;
            case GENERAL -> GENERAL_REPLY;
            default -> null;
        };
    }

    static boolean same(String left, String right) {
        return normalize(left).equals(normalize(right));
    }

    private static String normalize(String value) {
        return value == null ? "" : value.replaceAll("\\s+", " ").trim();
    }
}
