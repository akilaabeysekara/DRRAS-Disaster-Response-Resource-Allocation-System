package lk.ijse.drras.dto.person.volunteer;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VolunteerInternalDTO {

    private String id;

    private String fullName;

    private String phone;

    private String email;

    private String experience;

    private Boolean approved;

    private String rescueTeamId;

    private String userId;
}