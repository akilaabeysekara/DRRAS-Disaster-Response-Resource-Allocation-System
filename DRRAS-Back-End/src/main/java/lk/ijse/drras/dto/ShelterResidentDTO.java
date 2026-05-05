package lk.ijse.drras.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ShelterResidentDTO {

    private String id;

    @NotBlank(message = "Resident name is required")
    private String name;

    @NotNull(message = "Check-in time is required")
    private LocalDateTime checkInTime;

    @NotNull(message = "Shelter is required")
    private String shelterId;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}