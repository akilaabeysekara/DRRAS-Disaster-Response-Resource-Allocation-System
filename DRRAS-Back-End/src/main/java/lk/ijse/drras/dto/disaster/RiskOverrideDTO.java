package lk.ijse.drras.dto.disaster;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lk.ijse.drras.enums.disaster.RiskLevel;
import lombok.Data;

@Data
public class RiskOverrideDTO {

    @NotNull(message = "Risk level is required")
    private RiskLevel riskLevel;

    @NotBlank(message = "A risk override reason is required")
    @Size(max = 500, message = "Risk reason must not exceed 500 characters")
    private String reason;
}
