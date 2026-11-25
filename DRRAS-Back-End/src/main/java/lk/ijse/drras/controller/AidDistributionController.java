package lk.ijse.drras.controller;

import jakarta.validation.Valid;
import lk.ijse.drras.dto.AidDistributionDTO;
import lk.ijse.drras.service.AidDistributionService;
import lk.ijse.drras.util.APIResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/aid-distributions")
@RequiredArgsConstructor
public class AidDistributionController {

    private final AidDistributionService aidDistributionService;

    //Create
    @PostMapping
    public ResponseEntity<APIResponse<AidDistributionDTO>> createAidDistribution(
            @Valid @RequestBody AidDistributionDTO dto) {

        return ResponseEntity.ok(
                new APIResponse<>(
                        HttpStatus.OK.value(),
                        "Aid distribution created successfully",
                        aidDistributionService.createAidDistribution(dto)
                )
        );
    }

    //Update
    @PutMapping("/{id}")
    public ResponseEntity<APIResponse<AidDistributionDTO>> updateAidDistribution(
            @PathVariable UUID id,
            @Valid @RequestBody AidDistributionDTO dto) {

        return ResponseEntity.ok(
                new APIResponse<>(
                        HttpStatus.OK.value(),
                        "Aid distribution updated successfully",
                        aidDistributionService.updateAidDistribution(id, dto)
                )
        );
    }

    //Get by ID
    @GetMapping("/{id}")
    public ResponseEntity<APIResponse<AidDistributionDTO>> getById(@PathVariable UUID id) {

        return ResponseEntity.ok(
                new APIResponse<>(
                        HttpStatus.OK.value(),
                        "Aid distribution retrieved successfully",
                        aidDistributionService.getAidDistributionById(id)
                )
        );
    }

    //Get all
    @GetMapping
    public ResponseEntity<APIResponse<List<AidDistributionDTO>>> getAll() {

        return ResponseEntity.ok(
                new APIResponse<>(
                        HttpStatus.OK.value(),
                        "All aid distributions retrieved successfully",
                        aidDistributionService.getAllAidDistributions()
                )
        );
    }

    //Delete
    @DeleteMapping("/{id}")
    public ResponseEntity<APIResponse<Object>> delete(@PathVariable UUID id) {

        aidDistributionService.deleteAidDistribution(id);

        return ResponseEntity.ok(
                new APIResponse<>(
                        HttpStatus.OK.value(),
                        "Aid distribution deleted successfully",
                        null
                )
        );
    }
}