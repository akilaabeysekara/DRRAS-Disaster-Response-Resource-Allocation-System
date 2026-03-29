package lk.ijse.drras.dto.location.supplyroute;

import lk.ijse.drras.enums.resource.TransportType;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class SupplyRouteResponseDTO {

    private String id;

    private String routeName;

    private Double distanceKm;

    private TransportType transportType;

    private LocalDateTime departureTime;

    private LocalDateTime arrivalTime;

    private String originId;

    private String destinationId;

    private String vehicleId;

}