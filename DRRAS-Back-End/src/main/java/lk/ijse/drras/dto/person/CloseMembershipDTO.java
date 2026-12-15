package lk.ijse.drras.dto.person;

import jakarta.validation.constraints.NotNull;
import lk.ijse.drras.enums.person.MembershipReason;
import lombok.Data;

@Data
public class CloseMembershipDTO {

    @NotNull(message = "Reason is required")
    private MembershipReason reason;
}
