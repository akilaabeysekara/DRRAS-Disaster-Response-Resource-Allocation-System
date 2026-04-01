package lk.ijse.drras.controller.rescue;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lk.ijse.drras.dto.rescue.vehicleassignment.*;
import lk.ijse.drras.service.rescue.VehicleAssignmentService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/vehicle-assignments")
@RequiredArgsConstructor
public class VehicleAssignmentController {

    private final VehicleAssignmentService service;

    //Create assignment
    @PostMapping
    public VehicleAssignmentResponseDTO create(@Valid @RequestBody VehicleAssignmentCreateDTO dto) {
        return service.create(dto);
    }

    //Update assignment
    @PutMapping("/{id}")
    public VehicleAssignmentResponseDTO update(
            @PathVariable String id,
            @Valid @RequestBody VehicleAssignmentUpdateDTO dto
    ) {
        return service.update(id, dto);
    }

    //Get assignment by id
    @GetMapping("/{id}")
    public VehicleAssignmentResponseDTO getById(@PathVariable String id) {
        return service.getById(id);
    }

    //Get all assignments
    @GetMapping
    public List<VehicleAssignmentResponseDTO> getAll() {
        return service.getAll();
    }

    //Delete assignment
    @DeleteMapping("/{id}")
    public void delete(@PathVariable String id) {
        service.delete(id);
    }
}