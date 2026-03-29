package lk.ijse.drras.dto.location.supplyroute;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lk.ijse.drras.enums.resource.TransportType;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class SupplyRouteCreateDTO {

    @NotBlank(message = "Route name is required")
    private String routeName;

    @NotNull(message = "Distance is required")
    @Positive(message = "Distance must be positive")
    private Double distanceKm;

    @NotNull(message = "Transport type is required")
    private TransportType transportType;

    @NotNull(message = "Departure time is required")
    private LocalDateTime departureTime;

    @Future(message = "Arrival time must be in the future")
    private LocalDateTime arrivalTime;

    @NotBlank(message = "Origin location ID is required")
    private String originId;

    @NotBlank(message = "Destination location ID is required")
    private String destinationId;

    @NotBlank(message = "Vehicle ID is required")
    private String vehicleId;
}