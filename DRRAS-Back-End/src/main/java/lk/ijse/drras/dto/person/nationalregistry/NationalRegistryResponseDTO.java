package lk.ijse.drras.dto.person.nationalregistry;

import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NationalRegistryResponseDTO {

    private String nic;

    private String fullName;

    private LocalDate dateOfBirth;

    private String gender;

    private String address;

    private String district;

    private String phone;

}