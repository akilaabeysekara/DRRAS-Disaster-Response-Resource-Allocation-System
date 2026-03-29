package lk.ijse.drras.dto.person.donor;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DonorResponseDTO {

    private String id;
    private String name;
    private String email;
    private String phone;
    private String address;
    private String organization;

    private String userId;
    private int donationCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

}