package lk.ijse.drras.dto.rescue.rescuevehicle;

import jakarta.validation.constraints.*;
import lk.ijse.drras.enums.rescue.VehicleType;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RescueVehicleUpdateDTO {

    @NotNull(message = "Vehicle type cannot be null")
    private VehicleType vehicleType;

    @NotBlank(message = "Registration number cannot be empty")
    @Size(max = 20)
    private String registrationNumber;

    @Min(value = 1)
    @Max(value = 200)
    private Integer capacity;

    private Boolean active;

    private Boolean available;

    private String rescueTeamId;

    private String currentLocationId;
}