package lk.ijse.drras.controller.disaster;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lk.ijse.drras.dto.disaster.disasterevent.*;
import lk.ijse.drras.service.disaster.DisasterEventService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/disasters")
@RequiredArgsConstructor
public class DisasterEventController {

    private final DisasterEventService disasterEventService;

    //Create disaster
    @PostMapping
    public DisasterEventResponseDTO create(
            @Valid @RequestBody DisasterEventCreateDTO dto
    ) {
        return disasterEventService.create(dto);
    }

    //Update disaster
    @PutMapping
    public DisasterEventResponseDTO update(
            @Valid @RequestBody DisasterEventUpdateDTO dto
    ) {
        return disasterEventService.update(dto);
    }

    //Get disaster by id
    @GetMapping("/{id}")
    public DisasterEventResponseDTO getById(
            @PathVariable String id
    ) {
        return disasterEventService.getById(id);
    }

    //Get all disasters
    @GetMapping
    public List<DisasterEventResponseDTO> getAll() {
        return disasterEventService.getAll();
    }

    //Delete disaster
    @DeleteMapping("/{id}")
    public void delete(
            @PathVariable String id
    ) {
        disasterEventService.delete(id);
    }

}