package lk.ijse.drras.controller;
import lk.ijse.drras.controller.user.UserController;


import lk.ijse.drras.dto.user.UserDTO;
import lk.ijse.drras.dto.user.UserUpdateDTO;
import lk.ijse.drras.enums.UserRole;
import lk.ijse.drras.exception.CustomException;
import lk.ijse.drras.exception.GlobalExceptionHandler;
import lk.ijse.drras.exception.ResourceNotFoundException;
import lk.ijse.drras.service.user.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class UserControllerTest {

    private static final UUID USER_ID = UUID.fromString("cccccccc-cccc-cccc-cccc-ccccccccccc1");

    private final UserService userService = mock(UserService.class);
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new UserController(userService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void updateAcceptsABodyWithoutPasswordAndDoesNotReturnOne() throws Exception {
        UserDTO updated = new UserDTO();
        updated.setId(USER_ID.toString());
        updated.setUsername("nimal_p");
        updated.setEmail("nimal@example.com");
        updated.setPhone("0771234567");
        updated.setRole(UserRole.OFFICER);
        updated.setActive(true);
        updated.setPassword("must-not-serialize");
        when(userService.updateUser(eq(USER_ID), any(UserUpdateDTO.class))).thenReturn(updated);

        mockMvc.perform(put("/api/v1/users/{id}", USER_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"nimal_p","role":"OFFICER","active":true}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.username").value("nimal_p"))
                .andExpect(jsonPath("$.data.role").value("OFFICER"))
                .andExpect(jsonPath("$.data.password").doesNotExist());

        ArgumentCaptor<UserUpdateDTO> captor = ArgumentCaptor.forClass(UserUpdateDTO.class);
        verify(userService).updateUser(eq(USER_ID), captor.capture());
        assertThat(captor.getValue().getPassword()).isNull();
        assertThat(captor.getValue().getRole()).isEqualTo(UserRole.OFFICER);
    }

    @Test
    void missingUserOnReadIsNotFound() throws Exception {
        when(userService.getUserById(USER_ID)).thenThrow(new ResourceNotFoundException("User not found"));

        mockMvc.perform(get("/api/v1/users/{id}", USER_ID))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("User not found"));
    }

    @Test
    void missingUserOnUpdateIsNotFound() throws Exception {
        when(userService.updateUser(eq(USER_ID), any(UserUpdateDTO.class)))
                .thenThrow(new ResourceNotFoundException("User not found"));

        mockMvc.perform(put("/api/v1/users/{id}", USER_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void missingUserOnDeleteIsNotFound() throws Exception {
        org.mockito.Mockito.doThrow(new ResourceNotFoundException("User not found"))
                .when(userService).deleteUser(USER_ID);

        mockMvc.perform(delete("/api/v1/users/{id}", USER_ID))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void lastAdminDeleteIsAClientError() throws Exception {
        org.mockito.Mockito.doThrow(new CustomException("The last active administrator cannot be deleted"))
                .when(userService).deleteUser(USER_ID);

        mockMvc.perform(delete("/api/v1/users/{id}", USER_ID))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("The last active administrator cannot be deleted"));
    }
}
