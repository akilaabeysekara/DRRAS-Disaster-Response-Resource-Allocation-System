package lk.ijse.drras.mapper.rescue;

import lk.ijse.drras.dto.rescue.rescuevehicle.*;
import lk.ijse.drras.entity.location.GeoLocation;
import lk.ijse.drras.entity.rescue.RescueTeam;
import lk.ijse.drras.entity.rescue.RescueVehicle;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class RescueVehicleMapper {

    // CreateDTO >>>> Entity
    public RescueVehicle toEntity(RescueVehicleCreateDTO dto) {

        if (dto == null) return null;

        RescueVehicle vehicle = new RescueVehicle();

        vehicle.setId(dto.getId());
        vehicle.setVehicleType(dto.getVehicleType());
        vehicle.setRegistrationNumber(dto.getRegistrationNumber());
        vehicle.setCapacity(dto.getCapacity());
        vehicle.setActive(dto.getActive());
        vehicle.setAvailable(dto.getAvailable());

        if (dto.getRescueTeamId() != null) {
            RescueTeam team = new RescueTeam();
            team.setId(dto.getRescueTeamId());
            vehicle.setRescueTeam(team);
        }

        if (dto.getCurrentLocationId() != null) {
            GeoLocation location = new GeoLocation();
            location.setId(dto.getCurrentLocationId());
            vehicle.setCurrentLocation(location);
        }

        return vehicle;
    }

    // Entity >>>> ResponseDTO
    public RescueVehicleResponseDTO toResponseDTO(RescueVehicle vehicle) {

        if (vehicle == null) return null;

        RescueVehicleResponseDTO dto = new RescueVehicleResponseDTO();

        dto.setId(vehicle.getId());
        dto.setVehicleType(vehicle.getVehicleType());
        dto.setRegistrationNumber(vehicle.getRegistrationNumber());
        dto.setCapacity(vehicle.getCapacity());
        dto.setActive(vehicle.getActive());
        dto.setAvailable(vehicle.getAvailable());

        if (vehicle.getRescueTeam() != null) {
            dto.setRescueTeamId(vehicle.getRescueTeam().getId());
        }

        if (vehicle.getCurrentLocation() != null) {
            dto.setCurrentLocationId(vehicle.getCurrentLocation().getId());
        }

        return dto;
    }

    // Entity >>>> InternalDTO
    public RescueVehicleInternalDTO toInternalDTO(RescueVehicle vehicle) {

        if (vehicle == null) return null;

        RescueVehicleInternalDTO dto = new RescueVehicleInternalDTO();

        dto.setId(vehicle.getId());
        dto.setVehicleType(vehicle.getVehicleType());
        dto.setRegistrationNumber(vehicle.getRegistrationNumber());
        dto.setCapacity(vehicle.getCapacity());
        dto.setActive(vehicle.getActive());
        dto.setAvailable(vehicle.getAvailable());

        if (vehicle.getRescueTeam() != null) {
            dto.setRescueTeamId(vehicle.getRescueTeam().getId());
        }

        if (vehicle.getCurrentLocation() != null) {
            dto.setCurrentLocationId(vehicle.getCurrentLocation().getId());
        }

        return dto;
    }

    // UpdateDTO >>>> Entity
    public void updateEntity(RescueVehicleUpdateDTO dto, RescueVehicle vehicle) {

        if (dto == null || vehicle == null) return;

        vehicle.setVehicleType(dto.getVehicleType());
        vehicle.setRegistrationNumber(dto.getRegistrationNumber());
        vehicle.setCapacity(dto.getCapacity());
        vehicle.setActive(dto.getActive());
        vehicle.setAvailable(dto.getAvailable());

        if (dto.getRescueTeamId() != null) {
            RescueTeam team = new RescueTeam();
            team.setId(dto.getRescueTeamId());
            vehicle.setRescueTeam(team);
        }

        if (dto.getCurrentLocationId() != null) {
            GeoLocation location = new GeoLocation();
            location.setId(dto.getCurrentLocationId());
            vehicle.setCurrentLocation(location);
        }
    }

    // List<Entity> >>>> List<ResponseDTO>
    public List<RescueVehicleResponseDTO> toResponseDTOList(List<RescueVehicle> vehicles) {

        if (vehicles == null) return null;

        return vehicles.stream()
                .map(this::toResponseDTO)
                .collect(Collectors.toList());
    }
}