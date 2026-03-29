package lk.ijse.drras.dto.person.volunteer;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VolunteerResponseDTO {

    private String id;

    private String fullName;

    private String phone;

    private String email;

    private String experience;

    private Boolean approved;

    private String rescueTeamId;

    private String userId;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}