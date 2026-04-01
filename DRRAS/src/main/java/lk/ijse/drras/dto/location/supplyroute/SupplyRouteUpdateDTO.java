package lk.ijse.drras.dto.location.supplyroute;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Positive;
import lk.ijse.drras.enums.resource.TransportType;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class SupplyRouteUpdateDTO {

    private String routeName;

    @Positive(message = "Distance must be positive")
    private Double distanceKm;

    private TransportType transportType;

    private LocalDateTime departureTime;

    @Future(message = "Arrival time must be in the future")
    private LocalDateTime arrivalTime;

    private String originId;

    private String destinationId;

    private String vehicleId;
}