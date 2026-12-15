package lk.ijse.drras.dto.victim;

import jakarta.validation.constraints.NotNull;
import lk.ijse.drras.enums.victim.RequestPersonRole;
import lombok.Data;

@Data
public class LinkPersonDTO {

    @NotNull(message = "Person is required")
    private String personId;

    @NotNull(message = "Role is required")
    private RequestPersonRole role;
}
