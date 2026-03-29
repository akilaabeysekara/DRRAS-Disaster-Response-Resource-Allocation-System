package lk.ijse.drras.dto.rescue.rescuevehicle;

import jakarta.validation.constraints.*;
import lk.ijse.drras.enums.rescue.VehicleType;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RescueVehicleCreateDTO {

    @NotBlank(message = "Vehicle ID is required")
    private String id;

    @NotNull(message = "Vehicle type is required")
    private VehicleType vehicleType;

    @NotBlank(message = "Registration number is required")
    @Size(max = 20, message = "Registration number must be less than 20 characters")
    private String registrationNumber;

    @NotNull(message = "Capacity is required")
    @Min(value = 1, message = "Capacity must be at least 1")
    @Max(value = 200, message = "Capacity cannot exceed 200")
    private Integer capacity;

    private Boolean active = true;

    private Boolean available = true;

    @NotBlank(message = "Rescue team ID is required")
    private String rescueTeamId;

    private String currentLocationId;
}