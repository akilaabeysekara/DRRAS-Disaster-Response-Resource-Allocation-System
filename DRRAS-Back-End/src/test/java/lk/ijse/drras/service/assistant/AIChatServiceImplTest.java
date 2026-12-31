package lk.ijse.drras.service.assistant;

import com.fasterxml.jackson.databind.ObjectMapper;
import lk.ijse.drras.dto.assistant.PublicGuidanceDTO;
import lk.ijse.drras.service.assistant.impl.AIChatServiceImpl;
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
        when(decisionSupportService.publicGuidance("risk status")).thenReturn(guidance());
        when(modelNarrator.configured()).thenReturn(false);

        var reply = service.chat("risk status", "Bearer secret-token");
        assertThat(reply.getMessage())
                .isEqualTo("Colombo's Kelani flood plain is classified as CRITICAL and needs attention.");
        assertThat(reply.isNarrationUnavailable()).isTrue();
        assertThat(service.chat("risk status", null).getMessage()).doesNotContain("DISASTER RISK SUMMARY");

        verify(modelNarrator, never()).narrate(anyString(), anyString());
        verify(decisionSupportService, never()).assist(anyString());
    }

    @Test
    void modelFailureFallsBackToADistinctExplanation() {
        when(decisionSupportService.publicGuidance("risk status")).thenReturn(guidance());
        when(modelNarrator.configured()).thenReturn(true);
        when(modelNarrator.narrate(anyString(), eq("risk status"))).thenReturn(null);

        var reply = service.chat("risk status", "Bearer secret-token");

        assertThat(reply.getMessage()).isEqualTo("Colombo's Kelani flood plain is classified as CRITICAL and needs attention.");
        assertThat(reply.getMessage()).isNotEqualTo(guidance().getRecordedAnswer());
        assertThat(reply.isNarrated()).isFalse();
        assertThat(reply.isNarrationUnavailable()).isTrue();
    }

    @Test
    void identicalModelTextIsReplacedSoTheModesStayDistinct() {
        when(decisionSupportService.publicGuidance("risk status")).thenReturn(guidance());
        when(modelNarrator.configured()).thenReturn(true);
        when(modelNarrator.narrate(anyString(), eq("risk status"))).thenReturn("  DISASTER RISK SUMMARY\nColombo - Kelani flood plain.  ");

        var reply = service.chat("risk status", null);
        assertThat(reply.getMessage())
                .isEqualTo("Colombo's Kelani flood plain is classified as CRITICAL and needs attention.");
        assertThat(reply.isNarrationUnavailable()).isTrue();
    }

    @Test
    void modelNarrationReceivesThePublicBriefRatherThanTheCallerToken() {
        when(decisionSupportService.publicGuidance("risk status")).thenReturn(guidance());
        when(modelNarrator.configured()).thenReturn(true);
        when(modelNarrator.narrate(eq("risk | district=Colombo | zone=Kelani flood plain | recorded=CRITICAL"), eq("risk status")))
                .thenReturn("The recorded critical area needs official warnings to be followed.");

        var reply = service.chat("risk status", "Bearer secret-token");
        assertThat(reply.getMessage())
                .isEqualTo("The recorded critical area needs official warnings to be followed.");
        assertThat(reply.isNarrated()).isTrue();
        assertThat(reply.isNarrationUnavailable()).isFalse();
        verify(modelNarrator).narrate("risk | district=Colombo | zone=Kelani flood plain | recorded=CRITICAL", "risk status");
    }

    @Test
    void greetingsAndAcknowledgementsStayLocal() {
        assertThat(service.chat("Hi", null).getMessage()).isEqualTo(
                "Hello! Welcome to DRRAS. I'm here to help you with disaster information, risk assessments, shelters and safety guidance. What would you like to know?");
        assertThat(service.chat("Hello", "Bearer secret-token").getMessage()).isEqualTo(
                "Hello! Welcome to DRRAS. I'm here to help you with disaster information, risk assessments, shelters and safety guidance. What would you like to know?");
        assertThat(service.chat("Thank you", null).getMessage()).isEqualTo(
                "You're welcome! Feel free to ask if you need any more information.");
        assertThat(service.chat("Hi", null).isNarrationUnavailable()).isFalse();

        verify(decisionSupportService, never()).publicGuidance(anyString());
        verify(modelNarrator, never()).configured();
        verify(modelNarrator, never()).narrate(anyString(), anyString());
    }

    @Test
    void unclearMessagesAskWhatIsNeededWithoutGroq() {
        assertThat(service.chat("Help", null).getMessage()).isEqualTo(
                "I'm happy to help! Could you describe what information or assistance you need? You can ask about disaster risks, affected areas, shelters or safety precautions.");
        assertThat(service.chat("I need help", null).getMessage()).isEqualTo(
                "I'm happy to help! Could you describe what information or assistance you need? You can ask about disaster risks, affected areas, shelters or safety precautions.");

        verify(decisionSupportService, never()).publicGuidance(anyString());
        verify(modelNarrator, never()).narrate(anyString(), anyString());
    }

    @Test
    void generalQuestionsStayLocalWithoutRiskRecords() {
        assertThat(service.chat("What is DRRAS?", null).getMessage()).isEqualTo(
                "I can help with recorded disaster risks, districts, shelters, and safety precautions. Ask about a place, a risk level, a shelter, or what to do in an emergency.");
        assertThat(service.chat("How does this chatbot work?", null).getMessage())
                .doesNotContain("DISASTER RISK SUMMARY", "Recorded risk areas");

        verify(decisionSupportService, never()).publicGuidance(anyString());
        verify(modelNarrator, never()).narrate(anyString(), anyString());
    }

    @Test
    void shortDisasterQuestionStillUsesDecisionSupportAndGroq() {
        when(decisionSupportService.publicGuidance("Flood in Galle")).thenReturn(guidance());
        when(modelNarrator.configured()).thenReturn(true);
        when(modelNarrator.narrate(anyString(), eq("Flood in Galle")))
                .thenReturn("Galle has a recorded flood risk that residents should follow official warnings for.");

        assertThat(service.chat("Flood in Galle", null).getMessage())
                .isEqualTo("Galle has a recorded flood risk that residents should follow official warnings for.");
        verify(decisionSupportService).publicGuidance("Flood in Galle");
        verify(modelNarrator).narrate(guidance().getFactBrief(), "Flood in Galle");
    }

    @Test
    void detailedQuestionStillUsesTheGroqNarrator() {
        when(decisionSupportService.publicGuidance("What precautions should people take during flooding?"))
                .thenReturn(guidance());
        when(modelNarrator.configured()).thenReturn(true);
        when(modelNarrator.narrate(anyString(), eq("What precautions should people take during flooding?")))
                .thenReturn("During flooding, move to higher ground and follow official warnings.");

        assertThat(service.chat("What precautions should people take during flooding?", null).getMessage())
                .isEqualTo("During flooding, move to higher ground and follow official warnings.");
        verify(modelNarrator).narrate(anyString(), eq("What precautions should people take during flooding?"));
    }

    @Test
    void modelPayloadDropsPhoneNumbersAndRecordFields() throws Exception {
        Map<String, Object> body = GroqNarrator.requestBody(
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
                "DISASTER RISK SUMMARY\nColombo - Kelani flood plain.",
                "risk | district=Colombo | zone=Kelani flood plain | recorded=CRITICAL",
                "Colombo's Kelani flood plain is classified as CRITICAL and needs attention.",
                List.of("risks"),
                false
        );
    }
}
