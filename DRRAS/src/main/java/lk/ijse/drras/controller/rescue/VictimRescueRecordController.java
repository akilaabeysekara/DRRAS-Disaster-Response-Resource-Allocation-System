package lk.ijse.drras.controller.rescue;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lk.ijse.drras.dto.rescue.victimrescuerecord.*;
import lk.ijse.drras.service.rescue.VictimRescueRecordService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/victim-rescue-records")
@RequiredArgsConstructor
public class VictimRescueRecordController {

    private final VictimRescueRecordService service;

    //Create rescue record
    @PostMapping
    public VictimRescueRecordResponseDTO create(
            @Valid @RequestBody VictimRescueRecordCreateDTO dto) {

        return service.create(dto);
    }

    //Update rescue record
    @PutMapping
    public VictimRescueRecordResponseDTO update(
            @Valid @RequestBody VictimRescueRecordUpdateDTO dto) {

        return service.update(dto);
    }

    //Get record by ID
    @GetMapping("/{id}")
    public VictimRescueRecordResponseDTO getById(@PathVariable String id) {

        return service.getById(id);
    }

    //Get all records
    @GetMapping
    public List<VictimRescueRecordResponseDTO> getAll() {

        return service.getAll();
    }

    //Delete record
    @DeleteMapping("/{id}")
    public void delete(@PathVariable String id) {

        service.delete(id);
    }
}