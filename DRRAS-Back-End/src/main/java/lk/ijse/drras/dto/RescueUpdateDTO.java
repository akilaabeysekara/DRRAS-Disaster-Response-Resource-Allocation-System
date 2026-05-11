package lk.ijse.drras.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class RescueUpdateDTO {

    private String id;

    @NotBlank(message = "Message is required")
    private String message;

    @NotBlank(message = "Rescue Mission ID is required")
    private String rescueMissionId;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}