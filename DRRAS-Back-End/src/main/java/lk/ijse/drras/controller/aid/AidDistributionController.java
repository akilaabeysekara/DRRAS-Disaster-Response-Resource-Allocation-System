package lk.ijse.drras.controller.aid;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lk.ijse.drras.dto.aid.aiddistribution.AidDistributionCreateDTO;
import lk.ijse.drras.dto.aid.aiddistribution.AidDistributionResponseDTO;
import lk.ijse.drras.dto.aid.aiddistribution.AidDistributionUpdateDTO;
import lk.ijse.drras.service.aid.AidDistributionService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/aid-distributions")
@RequiredArgsConstructor
public class AidDistributionController {

    private final AidDistributionService service;

    //Create distribution
    @PostMapping
    public AidDistributionResponseDTO create(
            @Valid @RequestBody AidDistributionCreateDTO dto
    ) {
        return service.create(dto);
    }

    //Get distribution by id
    @GetMapping("/{id}")
    public AidDistributionResponseDTO getById(@PathVariable String id) {
        return service.getById(id);
    }

    //Get all distributions
    @GetMapping
    public List<AidDistributionResponseDTO> getAll() {
        return service.getAll();
    }

    //Update distribution
    @PutMapping("/{id}")
    public AidDistributionResponseDTO update(
            @PathVariable String id,
            @Valid @RequestBody AidDistributionUpdateDTO dto
    ) {
        return service.update(id, dto);
    }

    //Delete distribution
    @DeleteMapping("/{id}")
    public void delete(@PathVariable String id) {
        service.delete(id);
    }
}