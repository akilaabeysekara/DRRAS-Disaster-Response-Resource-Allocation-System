package lk.ijse.drras.controller;
import lk.ijse.drras.controller.assistant.DecisionSupportController;


import lk.ijse.drras.dto.assistant.AssistantAnswerDTO;
import lk.ijse.drras.dto.assistant.PriorityRecommendationDTO;
import lk.ijse.drras.enums.victim.PriorityLevel;
import lk.ijse.drras.service.assistant.DecisionSupportService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class DecisionSupportControllerTest {

    private final DecisionSupportService decisionSupportService = mock(DecisionSupportService.class);
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new DecisionSupportController(decisionSupportService)).build();
    }

    @Test
    void priorityResponseOmitsContactFields() throws Exception {
        PriorityRecommendationDTO dto = new PriorityRecommendationDTO();
        dto.setVictimRequestId(UUID.randomUUID());
        dto.setPriorityLevel(PriorityLevel.CRITICAL);
        when(decisionSupportService.priorities(isNull(), isNull())).thenReturn(List.of(dto));

        mockMvc.perform(get("/api/v1/decision-support/priorities"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].priorityLevel").value("CRITICAL"))
                .andExpect(jsonPath("$.data[0].contactName").doesNotExist())
                .andExpect(jsonPath("$.data[0].contactNumber").doesNotExist())
                .andExpect(jsonPath("$.data[0].latitude").doesNotExist());
    }

    @Test
    void assistStaysOnTheJavaAnswer() throws Exception {
        when(decisionSupportService.assist(eq("status"))).thenReturn(new AssistantAnswerDTO(
                "No active area at or above HIGH is on record.",
                List.of("risks"),
                true,
                false
        ));

        mockMvc.perform(post("/api/v1/decision-support/assist")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"message\":\"status\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.answer").value("No active area at or above HIGH is on record."))
                .andExpect(jsonPath("$.data.narratedByModel").value(false))
                .andExpect(jsonPath("$.data.insufficientData").value(true));
    }

    @Test
    void nullPriorityListBecomesAnEmptyPayload() throws Exception {
        when(decisionSupportService.priorities(any(), any())).thenReturn(null);

        mockMvc.perform(get("/api/v1/decision-support/priorities"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").isEmpty());
    }
}
