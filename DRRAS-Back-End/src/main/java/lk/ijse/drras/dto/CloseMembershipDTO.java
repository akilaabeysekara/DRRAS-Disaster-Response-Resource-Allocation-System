package lk.ijse.drras.dto;

import jakarta.validation.constraints.NotNull;
import lk.ijse.drras.enums.MembershipReason;
import lombok.Data;

@Data
public class CloseMembershipDTO {

    @NotNull(message = "Reason is required")
    private MembershipReason reason;
}
