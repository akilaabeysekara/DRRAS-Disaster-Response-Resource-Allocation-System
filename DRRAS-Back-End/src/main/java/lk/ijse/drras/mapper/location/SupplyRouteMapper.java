package lk.ijse.drras.mapper.location;

import lk.ijse.drras.dto.location.supplyroute.*;
import lk.ijse.drras.entity.location.GeoLocation;
import lk.ijse.drras.entity.location.SupplyRoute;
import lk.ijse.drras.entity.rescue.RescueVehicle;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class SupplyRouteMapper {

    // CreateDTO >>>> Entity
    public SupplyRoute toEntity(SupplyRouteCreateDTO dto) {

        SupplyRoute route = new SupplyRoute();

        route.setRouteName(dto.getRouteName());
        route.setDistanceKm(dto.getDistanceKm());
        route.setTransportType(dto.getTransportType());
        route.setDepartureTime(dto.getDepartureTime());
        route.setArrivalTime(dto.getArrivalTime());

        GeoLocation origin = new GeoLocation();
        origin.setId(dto.getOriginId());
        route.setOrigin(origin);

        GeoLocation destination = new GeoLocation();
        destination.setId(dto.getDestinationId());
        route.setDestination(destination);

        RescueVehicle vehicle = new RescueVehicle();
        vehicle.setId(dto.getVehicleId());
        route.setVehicle(vehicle);

        return route;
    }

    // Entity >>>> ResponseDTO
    public SupplyRouteResponseDTO toResponseDTO(SupplyRoute entity) {

        SupplyRouteResponseDTO dto = new SupplyRouteResponseDTO();

        dto.setId(entity.getId());
        dto.setRouteName(entity.getRouteName());
        dto.setDistanceKm(entity.getDistanceKm());
        dto.setTransportType(entity.getTransportType());
        dto.setDepartureTime(entity.getDepartureTime());
        dto.setArrivalTime(entity.getArrivalTime());

        if (entity.getOrigin() != null)
            dto.setOriginId(entity.getOrigin().getId());

        if (entity.getDestination() != null)
            dto.setDestinationId(entity.getDestination().getId());

        if (entity.getVehicle() != null)
            dto.setVehicleId(entity.getVehicle().getId());

        return dto;
    }

    // Entity >>>> InternalDTO
    public SupplyRouteInternalDTO toInternalDTO(SupplyRoute entity) {

        SupplyRouteInternalDTO dto = new SupplyRouteInternalDTO();

        dto.setId(entity.getId());
        dto.setRouteName(entity.getRouteName());
        dto.setDistanceKm(entity.getDistanceKm());
        dto.setTransportType(entity.getTransportType());
        dto.setDepartureTime(entity.getDepartureTime());
        dto.setArrivalTime(entity.getArrivalTime());

        if (entity.getOrigin() != null)
            dto.setOriginId(entity.getOrigin().getId());

        if (entity.getDestination() != null)
            dto.setDestinationId(entity.getDestination().getId());

        if (entity.getVehicle() != null)
            dto.setVehicleId(entity.getVehicle().getId());

        return dto;
    }

    // UpdateDTO >>>> Entity
    public void updateEntity(SupplyRoute entity, SupplyRouteUpdateDTO dto) {

        if (dto.getRouteName() != null)
            entity.setRouteName(dto.getRouteName());

        if (dto.getDistanceKm() != null)
            entity.setDistanceKm(dto.getDistanceKm());

        if (dto.getTransportType() != null)
            entity.setTransportType(dto.getTransportType());

        if (dto.getDepartureTime() != null)
            entity.setDepartureTime(dto.getDepartureTime());

        if (dto.getArrivalTime() != null)
            entity.setArrivalTime(dto.getArrivalTime());

        if (dto.getOriginId() != null) {
            GeoLocation origin = new GeoLocation();
            origin.setId(dto.getOriginId());
            entity.setOrigin(origin);
        }

        if (dto.getDestinationId() != null) {
            GeoLocation destination = new GeoLocation();
            destination.setId(dto.getDestinationId());
            entity.setDestination(destination);
        }

        if (dto.getVehicleId() != null) {
            RescueVehicle vehicle = new RescueVehicle();
            vehicle.setId(dto.getVehicleId());
            entity.setVehicle(vehicle);
        }
    }

    // Entity List >>>> ResponseDTO List
    public List<SupplyRouteResponseDTO> toResponseDTOList(List<SupplyRoute> entities) {
        return entities.stream()
                .map(this::toResponseDTO)
                .collect(Collectors.toList());
    }

    // Entity List >>>> InternalDTO List
    public List<SupplyRouteInternalDTO> toInternalDTOList(List<SupplyRoute> entities) {
        return entities.stream()
                .map(this::toInternalDTO)
                .collect(Collectors.toList());
    }
}