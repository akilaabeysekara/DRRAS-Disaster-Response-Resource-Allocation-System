package lk.ijse.drras.dto.rescue.rescuevehicle;

import lk.ijse.drras.enums.rescue.VehicleType;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RescueVehicleResponseDTO {

    private String id;

    private VehicleType vehicleType;

    private String registrationNumber;

    private Integer capacity;

    private Boolean active;

    private Boolean available;

    private String rescueTeamId;

    private String currentLocationId;
}