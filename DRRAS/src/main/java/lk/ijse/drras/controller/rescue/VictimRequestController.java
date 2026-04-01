package lk.ijse.drras.controller.rescue;

import jakarta.validation.Valid;
import lk.ijse.drras.dto.rescue.victimrequest.*;
import lk.ijse.drras.service.rescue.VictimRequestService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/victim-requests")
@RequiredArgsConstructor
public class VictimRequestController {

    private final VictimRequestService service;

    //Create victim request
    @PostMapping
    public VictimRequestResponseDTO create(
            @Valid @RequestBody VictimRequestCreateDTO dto) {

        return service.create(dto);
    }

    //Update victim request
    @PutMapping("/{id}")
    public VictimRequestResponseDTO update(
            @PathVariable String id,
            @Valid @RequestBody VictimRequestUpdateDTO dto) {

        return service.update(id, dto);
    }

    //Get request by id
    @GetMapping("/{id}")
    public VictimRequestResponseDTO getById(@PathVariable String id) {

        return service.getById(id);
    }

    //Get all requests
    @GetMapping
    public List<VictimRequestResponseDTO> getAll() {

        return service.getAll();
    }

    //Delete request
    @DeleteMapping("/{id}")
    public void delete(@PathVariable String id) {

        service.delete(id);
    }
}