package lk.ijse.drras.mapper.rescue;

import lk.ijse.drras.dto.rescue.vehicleassignment.VehicleAssignmentCreateDTO;
import lk.ijse.drras.dto.rescue.vehicleassignment.VehicleAssignmentUpdateDTO;
import lk.ijse.drras.dto.rescue.vehicleassignment.VehicleAssignmentResponseDTO;
import lk.ijse.drras.dto.rescue.vehicleassignment.VehicleAssignmentInternalDTO;
import lk.ijse.drras.entity.rescue.VehicleAssignment;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class VehicleAssignmentMapper {

    // CreateDTO >>>> Entity
    public VehicleAssignment toEntity(VehicleAssignmentCreateDTO dto) {

        VehicleAssignment entity = new VehicleAssignment();

        entity.setAssignedAt(dto.getAssignedAt());
        entity.setReleasedAt(dto.getReleasedAt());
        entity.setReturnedAt(dto.getReturnedAt());
        entity.setAssignmentStatus(dto.getAssignmentStatus());

        return entity;
    }


    // Entity >>>> ResponseDTO
    public VehicleAssignmentResponseDTO toResponseDTO(VehicleAssignment entity) {

        VehicleAssignmentResponseDTO dto = new VehicleAssignmentResponseDTO();

        dto.setId(entity.getId());

        if (entity.getMission() != null) {
            dto.setMissionId(entity.getMission().getId());
        }

        if (entity.getVehicle() != null) {
            dto.setVehicleId(entity.getVehicle().getId());
        }

        dto.setAssignedAt(entity.getAssignedAt());
        dto.setReleasedAt(entity.getReleasedAt());
        dto.setReturnedAt(entity.getReturnedAt());
        dto.setAssignmentStatus(entity.getAssignmentStatus());

        dto.setCreatedAt(entity.getCreatedAt());
        dto.setUpdatedAt(entity.getUpdatedAt());

        return dto;
    }


    // Entity >>>> InternalDTO
    public VehicleAssignmentInternalDTO toInternalDTO(VehicleAssignment entity) {

        VehicleAssignmentInternalDTO dto = new VehicleAssignmentInternalDTO();

        dto.setId(entity.getId());

        if (entity.getMission() != null) {
            dto.setMissionId(entity.getMission().getId());
        }

        if (entity.getVehicle() != null) {
            dto.setVehicleId(entity.getVehicle().getId());
        }

        dto.setAssignedAt(entity.getAssignedAt());
        dto.setReleasedAt(entity.getReleasedAt());
        dto.setReturnedAt(entity.getReturnedAt());
        dto.setAssignmentStatus(entity.getAssignmentStatus());

        return dto;
    }


    // UpdateDTO >>>> Entity
    public void updateEntity(VehicleAssignmentUpdateDTO dto, VehicleAssignment entity) {

        if (dto.getAssignedAt() != null) {
            entity.setAssignedAt(dto.getAssignedAt());
        }

        if (dto.getReleasedAt() != null) {
            entity.setReleasedAt(dto.getReleasedAt());
        }

        if (dto.getReturnedAt() != null) {
            entity.setReturnedAt(dto.getReturnedAt());
        }

        if (dto.getAssignmentStatus() != null) {
            entity.setAssignmentStatus(dto.getAssignmentStatus());
        }
    }


    // Entity List >>>> ResponseDTO List
    public List<VehicleAssignmentResponseDTO> toResponseDTOList(List<VehicleAssignment> entities) {
        return entities.stream()
                .map(this::toResponseDTO)
                .collect(Collectors.toList());
    }

}