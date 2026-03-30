package lk.ijse.drras.controller.shelter;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lk.ijse.drras.dto.shelter.evacuationplan.*;
import lk.ijse.drras.service.shelter.EvacuationPlanService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/evacuation-plans")
@RequiredArgsConstructor
public class EvacuationPlanController {

    private final EvacuationPlanService service;

    //Create evacuation plan
    @PostMapping
    public EvacuationPlanResponseDTO create(
            @Valid @RequestBody EvacuationPlanCreateDTO dto
    ) {
        return service.createEvacuationPlan(dto);
    }

    //Update evacuation plan
    @PutMapping("/{id}")
    public EvacuationPlanResponseDTO update(
            @PathVariable String id,
            @Valid @RequestBody EvacuationPlanUpdateDTO dto
    ) {
        return service.updateEvacuationPlan(id, dto);
    }

    //Get evacuation plan by ID
    @GetMapping("/{id}")
    public EvacuationPlanResponseDTO getById(
            @PathVariable String id
    ) {
        return service.getEvacuationPlan(id);
    }

    //Get all evacuation plans
    @GetMapping
    public List<EvacuationPlanResponseDTO> getAll() {
        return service.getAllEvacuationPlans();
    }

    //Delete evacuation plan
    @DeleteMapping("/{id}")
    public void delete(
            @PathVariable String id
    ) {
        service.deleteEvacuationPlan(id);
    }
}