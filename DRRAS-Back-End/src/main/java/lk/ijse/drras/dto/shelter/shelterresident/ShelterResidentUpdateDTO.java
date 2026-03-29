package lk.ijse.drras.dto.shelter.shelterresident;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class ShelterResidentUpdateDTO {

    @NotBlank(message = "Shelter Resident ID is required")
    private String id;

    private LocalDateTime checkOutTime;
}