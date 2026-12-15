package lk.ijse.drras.dto.person;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lk.ijse.drras.enums.victim.RequestPersonRole;
import lk.ijse.drras.enums.person.VerificationStatus;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class PersonDTO {

    private String id;

    @Size(max = 100, message = "Name must not exceed 100 characters")
    private String name;

    @Pattern(regexp = "^\\+?[0-9]{10}$", message = "Invalid phone number format")
    private String phone;

    private LocalDate dateOfBirth;

    @PositiveOrZero(message = "Approximate age cannot be negative")
    private Integer approximateAge;

    @Size(max = 500, message = "Notes must not exceed 500 characters")
    private String notes;

    private VerificationStatus identityStatus;

    private RequestPersonRole requestRole;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
