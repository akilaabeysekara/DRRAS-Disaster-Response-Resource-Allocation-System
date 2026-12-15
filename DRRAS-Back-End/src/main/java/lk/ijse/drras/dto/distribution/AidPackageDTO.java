package lk.ijse.drras.dto.distribution;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lk.ijse.drras.enums.distribution.AidPackageType;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class AidPackageDTO {

    private String id;

    @NotBlank(message = "Name is required")
    @Size(max = 100, message = "Name must not exceed 100 characters")
    private String name;

    @NotNull(message = "Aid package type is required")
    private AidPackageType type;

    private String description;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}