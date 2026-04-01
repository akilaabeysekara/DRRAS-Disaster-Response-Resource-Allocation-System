package lk.ijse.drras.dto.person.donor;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DonorInternalDTO {

    private String id;
    private String name;
    private String email;
    private String phone;
    private String address;
    private String organization;

    private String userId;
}