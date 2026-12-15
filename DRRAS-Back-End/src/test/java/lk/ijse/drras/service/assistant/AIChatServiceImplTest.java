package lk.ijse.drras.service.assistant;

import com.fasterxml.jackson.databind.ObjectMapper;
import lk.ijse.drras.dto.assistant.PublicGuidanceDTO;
import lk.ijse.drras.service.assistant.DecisionSupportService;
import lk.ijse.drras.service.assistant.ModelNarrator;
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
    void missingTokenReturnsThePreparedExplanationWithoutCallingTheModel() {
        when(decisionSupportService.publicGuidance("status")).thenReturn(guidance());
        when(modelNarrator.configured()).thenReturn(false);

        assertThat(service.chat("status", "Bearer secret-token"))
                .isEqualTo("Colombo's Kelani flood plain is classified as CRITICAL and needs attention.");
        assertThat(service.chat("status", null)).doesNotContain("DISASTER RISK SUMMARY");

        verify(modelNarrator, never()).narrate(anyString(), anyString());
        verify(decisionSupportService, never()).assist(anyString());
    }

    @Test
    void modelFailureFallsBackToADistinctExplanation() {
        when(decisionSupportService.publicGuidance("status")).thenReturn(guidance());
        when(modelNarrator.configured()).thenReturn(true);
        when(modelNarrator.narrate(anyString(), eq("status"))).thenReturn(null);

        String narrated = service.chat("status", "Bearer secret-token");

        assertThat(narrated).isEqualTo("Colombo's Kelani flood plain is classified as CRITICAL and needs attention.");
        assertThat(narrated).isNotEqualTo(guidance().getRecordedAnswer());
    }

    @Test
    void identicalModelTextIsReplacedSoTheModesStayDistinct() {
        when(decisionSupportService.publicGuidance("status")).thenReturn(guidance());
        when(modelNarrator.configured()).thenReturn(true);
        when(modelNarrator.narrate(anyString(), eq("status"))).thenReturn("  DISASTER RISK SUMMARY\nColombo — Kelani flood plain.  ");

        assertThat(service.chat("status", null))
                .isEqualTo("Colombo's Kelani flood plain is classified as CRITICAL and needs attention.");
    }

    @Test
    void modelNarrationReceivesThePublicBriefRatherThanTheCallerToken() {
        when(decisionSupportService.publicGuidance("status")).thenReturn(guidance());
        when(modelNarrator.configured()).thenReturn(true);
        when(modelNarrator.narrate(eq("risk | district=Colombo | zone=Kelani flood plain | recorded=CRITICAL"), eq("status")))
                .thenReturn("The recorded critical area needs official warnings to be followed.");

        assertThat(service.chat("status", "Bearer secret-token"))
                .isEqualTo("The recorded critical area needs official warnings to be followed.");
        verify(modelNarrator).narrate("risk | district=Colombo | zone=Kelani flood plain | recorded=CRITICAL", "status");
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

    private static PublicGuidanceDTO guidance() {
        return new PublicGuidanceDTO(
                "DISASTER RISK SUMMARY\nColombo — Kelani flood plain.",
                "risk | district=Colombo | zone=Kelani flood plain | recorded=CRITICAL",
                "Colombo's Kelani flood plain is classified as CRITICAL and needs attention.",
                List.of("risks"),
                false
        );
    }
}
