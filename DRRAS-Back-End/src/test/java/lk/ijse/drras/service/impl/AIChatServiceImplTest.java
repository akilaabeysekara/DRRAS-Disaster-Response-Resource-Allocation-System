package lk.ijse.drras.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import lk.ijse.drras.dto.AssistantAnswerDTO;
import lk.ijse.drras.service.DecisionSupportService;
import lk.ijse.drras.service.ModelNarrator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AIChatServiceImplTest {

    @Mock private DecisionSupportService decisionSupportService;
    @Mock private ModelNarrator modelNarrator;
    @InjectMocks private AIChatServiceImpl service;

    @Test
    void missingTokenReturnsTheJavaAnswerWithoutCallingTheModel() {
        when(decisionSupportService.assist("status")).thenReturn(answer("2 high-risk zones"));
        when(modelNarrator.configured()).thenReturn(false);

        assertThat(service.chat("status", "Bearer secret-token")).isEqualTo("2 high-risk zones");

        verify(modelNarrator, never()).narrate(anyString(), anyString());
    }

    @Test
    void modelFailureFallsBackToTheJavaAnswer() {
        when(decisionSupportService.assist("status")).thenReturn(answer("Zone Colombo is HIGH"));
        when(modelNarrator.configured()).thenReturn(true);
        when(modelNarrator.narrate("Zone Colombo is HIGH", "status")).thenReturn(null);

        assertThat(service.chat("status", "Bearer secret-token")).isEqualTo("Zone Colombo is HIGH");
    }

    @Test
    void modelNarrationReceivesTheRedactedAnswerRatherThanTheCallerToken() {
        when(decisionSupportService.assist("status")).thenReturn(answer("Zone Colombo is HIGH"));
        when(modelNarrator.configured()).thenReturn(true);
        when(modelNarrator.narrate(eq("Zone Colombo is HIGH"), eq("status"))).thenReturn("Narrated zone level.");

        assertThat(service.chat("status", "Bearer secret-token")).isEqualTo("Narrated zone level.");
        verify(modelNarrator).narrate("Zone Colombo is HIGH", "status");
    }

    @Test
    void modelPayloadDropsPhoneNumbersAndRecordFields() throws Exception {
        Map<String, Object> body = HuggingFaceNarrator.requestBody(
                "model",
                "Zone Colombo is HIGH. Call 0771234567.",
                "What about Nimal?"
        );

        String json = new ObjectMapper().writeValueAsString(body);
        assertThat(json).contains("Zone Colombo is HIGH");
        assertThat(json).contains("[redacted-phone]");
        assertThat(json).doesNotContain(
                "0771234567",
                "contactName",
                "contactNumber",
                "latitude",
                "longitude",
                "Bearer",
                "secret-token",
                "HF_TOKEN");
    }

    private static AssistantAnswerDTO answer(String text) {
        return new AssistantAnswerDTO(text, List.of("risks"), false, false);
    }
}
