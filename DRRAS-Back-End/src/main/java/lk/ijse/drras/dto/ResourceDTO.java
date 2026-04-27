package lk.ijse.drras.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lk.ijse.drras.enums.ResourceType;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ResourceDTO {

    private String id;

    @NotBlank(message = "Resource name is required")
    @Size(max = 100, message = "Name must not exceed 100 characters")
    private String name;

    @NotBlank(message = "Unit is required")
    @Size(max = 50, message = "Unit must not exceed 50 characters")
    private String unit;

    @NotNull(message = "Resource type is required")
    private ResourceType type;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}