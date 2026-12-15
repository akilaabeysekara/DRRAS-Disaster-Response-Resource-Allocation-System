package lk.ijse.drras.controller.distribution;
import lk.ijse.drras.controller.Pages;


import jakarta.validation.Valid;
import lk.ijse.drras.dto.distribution.AidPackageDTO;
import lk.ijse.drras.service.distribution.AidPackageService;
import lk.ijse.drras.util.APIResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;
import lk.ijse.drras.util.SortFields;
import org.springframework.web.bind.annotation.RequestParam;

@RestController
@RequestMapping("/api/v1/aid-packages")
@RequiredArgsConstructor
public class AidPackageController {

    private final AidPackageService aidPackageService;

    //Create
    @PostMapping
    public ResponseEntity<APIResponse<AidPackageDTO>> createAidPackage(@Valid @RequestBody AidPackageDTO dto) {

        AidPackageDTO created = aidPackageService.createAidPackage(dto);

        return ResponseEntity.ok(
                new APIResponse<>(
                        HttpStatus.OK.value(),
                        "Aid package created successfully",
                        created
                )
        );
    }

    //Update
    @PutMapping("/{id}")
    public ResponseEntity<APIResponse<AidPackageDTO>> updateAidPackage(
            @PathVariable UUID id,
            @Valid @RequestBody AidPackageDTO dto) {

        AidPackageDTO updated = aidPackageService.updateAidPackage(id, dto);

        return ResponseEntity.ok(
                new APIResponse<>(
                        HttpStatus.OK.value(),
                        "Aid package updated successfully",
                        updated
                )
        );
    }

    //Get by ID
    @GetMapping("/{id}")
    public ResponseEntity<APIResponse<AidPackageDTO>> getAidPackageById(@PathVariable UUID id) {

        AidPackageDTO dto = aidPackageService.getAidPackageById(id);

        return ResponseEntity.ok(
                new APIResponse<>(
                        HttpStatus.OK.value(),
                        "Aid package retrieved successfully",
                        dto
                )
        );
    }

    //Get all
    @GetMapping
    public ResponseEntity<APIResponse<?>> getAllAidPackages(
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size,
            @RequestParam(required = false) String sort) {
        return ResponseEntity.ok(new APIResponse<>(
                HttpStatus.OK.value(),
                "Aid packages retrieved successfully",
                Pages.list(page, size, sort, SortFields.AID_PACKAGE, SortFields.ID,
                        aidPackageService::getAllAidPackages,
                        aidPackageService::pageAidPackages)
        ));
    }

    //Delete
    @DeleteMapping("/{id}")
    public ResponseEntity<APIResponse<Object>> deleteAidPackage(@PathVariable UUID id) {

        aidPackageService.deleteAidPackage(id);

        return ResponseEntity.ok(
                new APIResponse<>(
                        HttpStatus.OK.value(),
                        "Aid package deleted successfully",
                        null
                )
        );
    }
}