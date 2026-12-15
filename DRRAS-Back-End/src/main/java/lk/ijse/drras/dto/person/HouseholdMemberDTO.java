package lk.ijse.drras.dto.person;

import jakarta.validation.constraints.NotNull;
import lk.ijse.drras.enums.person.MembershipReason;
import lk.ijse.drras.enums.person.MembershipRole;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class HouseholdMemberDTO {

    private String id;

    @NotNull(message = "Person is required")
    private String personId;

    @NotNull(message = "Role is required")
    private MembershipRole role;

    private String guardianPersonId;

    @NotNull(message = "Reason is required")
    private MembershipReason reason;

    private String householdId;
    private LocalDateTime joinedAt;
    private LocalDateTime leftAt;
}
