package lk.ijse.drras.service.rescue;

import lk.ijse.drras.dto.rescue.vehicleassignment.VehicleAssignmentCreateDTO;
import lk.ijse.drras.dto.rescue.vehicleassignment.VehicleAssignmentUpdateDTO;
import lk.ijse.drras.dto.rescue.vehicleassignment.VehicleAssignmentResponseDTO;
import lk.ijse.drras.dto.rescue.vehicleassignment.VehicleAssignmentInternalDTO;

import java.util.List;

public interface VehicleAssignmentService {

    //Create assignment
    VehicleAssignmentResponseDTO create(VehicleAssignmentCreateDTO dto);

    //Update assignment
    VehicleAssignmentResponseDTO update(String id, VehicleAssignmentUpdateDTO dto);

    //Get by id
    VehicleAssignmentResponseDTO getById(String id);

    //Get all
    List<VehicleAssignmentResponseDTO> getAll();

    //Delete assignment
    void delete(String id);

    //Internal usage
    VehicleAssignmentInternalDTO getInternal(String id);
}