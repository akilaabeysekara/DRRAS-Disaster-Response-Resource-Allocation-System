package lk.ijse.drras.dto.resource.resourceallocation;

import jakarta.validation.constraints.*;
import lk.ijse.drras.enums.resource.AllocationStatus;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class ResourceAllocationUpdateDTO {

    @NotNull(message = "Allocated quantity is required")
    @Min(value = 1, message = "Allocated quantity must be at least 1")
    private Integer allocatedQuantity;

    @NotNull(message = "Allocation status is required")
    private AllocationStatus status;

    private LocalDateTime allocatedAt;

    @Size(max = 500, message = "Notes cannot exceed 500 characters")
    private String notes;
}