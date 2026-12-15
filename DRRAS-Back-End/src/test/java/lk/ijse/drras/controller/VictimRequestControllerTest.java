package lk.ijse.drras.controller;
import lk.ijse.drras.controller.victim.VictimRequestController;


import lk.ijse.drras.dto.victim.VictimRequestDTO;
import lk.ijse.drras.enums.victim.PriorityLevel;
import lk.ijse.drras.enums.victim.RequestStatus;
import lk.ijse.drras.exception.CustomException;
import lk.ijse.drras.exception.GlobalExceptionHandler;
import lk.ijse.drras.service.victim.VictimRequestService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class VictimRequestControllerTest {

    private final VictimRequestService victimRequestService = mock(VictimRequestService.class);
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new VictimRequestController(victimRequestService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void invalidStatusTransitionIsRejectedWithTheBusinessMessage() throws Exception {
        UUID id = UUID.fromString("cccccccc-cccc-cccc-cccc-ccccccccccc1");
        when(victimRequestService.updateVictimRequest(eq(id), any())).thenThrow(new CustomException(
                "Invalid victim request status transition from PENDING to COMPLETED"));

        mockMvc.perform(put("/api/v1/victim-requests/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "emergencyType": "FLOOD",
                                  "assistanceType": "RESCUE",
                                  "description": "Family trapped",
                                  "numberOfPeople": 4,
                                  "condition": "INJURED",
                                  "contactName": "Kamal Silva",
                                  "contactNumber": "0771234567",
                                  "priorityLevel": "LOW",
                                  "status": "COMPLETED",
                                  "disasterEventId": "aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaa1",
                                  "locationId": "bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbb1"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message")
                        .value("Invalid victim request status transition from PENDING to COMPLETED"));
    }

    @Test
    void openPathReturnsThePriorityOrderedList() throws Exception {
        VictimRequestDTO critical = new VictimRequestDTO();
        critical.setId("00000000-0000-0000-0000-000000000003");
        critical.setPriorityLevel(PriorityLevel.CRITICAL);
        critical.setStatus(RequestStatus.PENDING);
        when(victimRequestService.getOpenVictimRequestsByPriority()).thenReturn(List.of(critical));

        mockMvc.perform(get("/api/v1/victim-requests/open"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Open victim requests retrieved successfully"))
                .andExpect(jsonPath("$.data[0].id").value(critical.getId()))
                .andExpect(jsonPath("$.data[0].priorityLevel").value("CRITICAL"))
                .andExpect(jsonPath("$.data[0].status").value("PENDING"));

        verify(victimRequestService).getOpenVictimRequestsByPriority();
        verify(victimRequestService, never()).getVictimRequestById(any());
    }
}
