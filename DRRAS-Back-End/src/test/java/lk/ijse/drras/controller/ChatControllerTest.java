package lk.ijse.drras.controller;
import lk.ijse.drras.controller.assistant.ChatController;


import lk.ijse.drras.dto.assistant.PublicGuidanceDTO;
import lk.ijse.drras.service.assistant.DecisionSupportService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class ChatControllerTest {

    private final DecisionSupportService decisionSupportService = mock(DecisionSupportService.class);
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new ChatController(decisionSupportService)).build();
    }

    @Test
    void nullAssistantReplyBecomesAResponseInsteadOfFailing() throws Exception {
        when(decisionSupportService.publicGuidance("status")).thenReturn(new PublicGuidanceDTO(null, "", "", List.of(), true));

        mockMvc.perform(post("/api/v1/chat/message")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"message\":\"status\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.response").isNotEmpty());
        verify(decisionSupportService, never()).assist(any());
    }

    @Test
    void blankMessageIsRejected() throws Exception {
        mockMvc.perform(post("/api/v1/chat/message")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());
        verify(decisionSupportService, never()).publicGuidance(any());
        verify(decisionSupportService, never()).assist(any());
    }

    @Test
    void recordedModeReturnsThePublicRecordAndDoesNotAskForOperationalData() throws Exception {
        when(decisionSupportService.publicGuidance("risks in Kandy")).thenReturn(new PublicGuidanceDTO(
                "DISASTER RISK SUMMARY\nKandy — Peradeniya cutting.",
                "facts",
                "explanation",
                List.of("risks"),
                false
        ));

        mockMvc.perform(post("/api/v1/chat/message")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"message\":\"risks in Kandy\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.response").value("DISASTER RISK SUMMARY\nKandy — Peradeniya cutting."));
        verify(decisionSupportService, never()).assist(any());
    }
}
