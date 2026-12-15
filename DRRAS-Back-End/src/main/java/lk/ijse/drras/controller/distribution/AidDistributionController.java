package lk.ijse.drras.controller.distribution;
import lk.ijse.drras.controller.Pages;


import jakarta.validation.Valid;
import lk.ijse.drras.dto.distribution.AidDistributionDTO;
import lk.ijse.drras.dto.distribution.DistributionEventDTO;
import lk.ijse.drras.dto.distribution.DistributionLineDTO;
import lk.ijse.drras.dto.distribution.HandoverConfirmDTO;
import lk.ijse.drras.dto.victim.VictimRequestDTO;
import lk.ijse.drras.service.distribution.AidDistributionService;
import lk.ijse.drras.util.APIResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;
import lk.ijse.drras.util.SortFields;
import org.springframework.web.bind.annotation.RequestParam;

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
    @GetMapping("/candidates")
    public ResponseEntity<APIResponse<List<VictimRequestDTO>>> getPriorityCandidates() {
        return ResponseEntity.ok(new APIResponse<>(
                HttpStatus.OK.value(),
                "Priority candidates retrieved successfully",
                aidDistributionService.getPriorityCandidates()
        ));
    }

    @PostMapping("/{id}/dispatch")
    public ResponseEntity<APIResponse<AidDistributionDTO>> dispatch(@PathVariable UUID id) {
        return ResponseEntity.ok(new APIResponse<>(
                HttpStatus.OK.value(),
                "Aid package dispatched successfully",
                aidDistributionService.dispatch(id)
        ));
    }

    @PostMapping("/{id}/deliver")
    public ResponseEntity<APIResponse<AidDistributionDTO>> deliver(@PathVariable UUID id) {
        return ResponseEntity.ok(new APIResponse<>(
                HttpStatus.OK.value(),
                "Aid package delivered successfully",
                aidDistributionService.deliver(id)
        ));
    }

    @PostMapping("/{id}/confirm")
    public ResponseEntity<APIResponse<AidDistributionDTO>> confirm(
            @PathVariable UUID id,
            @RequestBody(required = false) @Valid HandoverConfirmDTO handover) {
        return ResponseEntity.ok(new APIResponse<>(
                HttpStatus.OK.value(),
                "Recipient confirmation recorded successfully",
                aidDistributionService.confirm(id, handover)
        ));
    }

    @GetMapping("/{id}/lines")
    public ResponseEntity<APIResponse<List<DistributionLineDTO>>> getLines(@PathVariable UUID id) {
        return ResponseEntity.ok(new APIResponse<>(
                HttpStatus.OK.value(),
                "Aid distribution lines retrieved successfully",
                aidDistributionService.getLines(id)
        ));
    }

    @PostMapping("/{id}/cancel")
    public ResponseEntity<APIResponse<AidDistributionDTO>> cancel(@PathVariable UUID id) {
        return ResponseEntity.ok(new APIResponse<>(
                HttpStatus.OK.value(),
                "Aid distribution cancelled successfully",
                aidDistributionService.cancel(id)
        ));
    }

    @GetMapping("/{id}/events")
    public ResponseEntity<APIResponse<List<DistributionEventDTO>>> getHistory(@PathVariable UUID id) {
        return ResponseEntity.ok(new APIResponse<>(
                HttpStatus.OK.value(),
                "Aid distribution history retrieved successfully",
                aidDistributionService.getDistributionHistory(id)
        ));
    }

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
    public ResponseEntity<APIResponse<?>> getAll(
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size,
            @RequestParam(required = false) String sort) {
        return ResponseEntity.ok(new APIResponse<>(
                HttpStatus.OK.value(),
                "All aid distributions retrieved successfully",
                Pages.list(page, size, sort, SortFields.AID_DISTRIBUTION, SortFields.ID,
                        aidDistributionService::getAllAidDistributions,
                        aidDistributionService::pageAidDistributions)
        ));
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