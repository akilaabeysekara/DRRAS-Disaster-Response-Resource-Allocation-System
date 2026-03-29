package lk.ijse.drras.dto.person.nationalregistry;

import jakarta.validation.constraints.*;
import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NationalRegistryInternalDTO {

    @NotBlank
    @Pattern(
            regexp = "^(\\d{12}|\\d{9}[Vv])$"
    )
    private String nic;

    @NotBlank
    @Size(min = 3, max = 120)
    private String fullName;

    @NotNull
    @Past
    private LocalDate dateOfBirth;

    @Pattern(
            regexp = "^(Male|Female|Other)$"
    )
    private String gender;

    private String address;

    private String district;

    @Pattern(
            regexp = "^(070|071|072|074|075|076|077|078)\\d{7}$"
    )
    private String phone;

}