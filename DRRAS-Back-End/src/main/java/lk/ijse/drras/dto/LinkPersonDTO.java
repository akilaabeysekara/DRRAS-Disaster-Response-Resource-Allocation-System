package lk.ijse.drras.dto;

import jakarta.validation.constraints.NotNull;
import lk.ijse.drras.enums.RequestPersonRole;
import lombok.Data;

@Data
public class LinkPersonDTO {

    @NotNull(message = "Person is required")
    private String personId;

    @NotNull(message = "Role is required")
    private RequestPersonRole role;
}
