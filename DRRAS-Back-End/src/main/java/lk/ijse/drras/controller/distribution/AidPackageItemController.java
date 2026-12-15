package lk.ijse.drras.controller.distribution;
import lk.ijse.drras.controller.Pages;


import jakarta.validation.Valid;
import lk.ijse.drras.dto.distribution.AidPackageItemDTO;
import lk.ijse.drras.service.distribution.AidPackageItemService;
import lk.ijse.drras.util.APIResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;
import lk.ijse.drras.util.SortFields;
import org.springframework.web.bind.annotation.RequestParam;

@RestController
@RequestMapping("/api/v1/aid-package-items")
@RequiredArgsConstructor
public class AidPackageItemController {

    private final AidPackageItemService aidPackageItemService;

    //Create
    @PostMapping
    public ResponseEntity<APIResponse<AidPackageItemDTO>> create(@Valid @RequestBody AidPackageItemDTO dto) {

        AidPackageItemDTO created = aidPackageItemService.createAidPackageItem(dto);

        return ResponseEntity.ok(
                new APIResponse<>(
                        HttpStatus.OK.value(),
                        "Aid package item created successfully",
                        created
                )
        );
    }

    //Update
    @PutMapping("/{id}")
    public ResponseEntity<APIResponse<AidPackageItemDTO>> update(
            @PathVariable UUID id,
            @Valid @RequestBody AidPackageItemDTO dto) {

        AidPackageItemDTO updated = aidPackageItemService.updateAidPackageItem(id, dto);

        return ResponseEntity.ok(
                new APIResponse<>(
                        HttpStatus.OK.value(),
                        "Aid package item updated successfully",
                        updated
                )
        );
    }

    //Get by ID
    @GetMapping("/{id}")
    public ResponseEntity<APIResponse<AidPackageItemDTO>> getById(@PathVariable UUID id) {

        AidPackageItemDTO item = aidPackageItemService.getAidPackageItemById(id);

        return ResponseEntity.ok(
                new APIResponse<>(
                        HttpStatus.OK.value(),
                        "Aid package item retrieved successfully",
                        item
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
                "Aid package items retrieved successfully",
                Pages.list(page, size, sort, SortFields.AID_PACKAGE_ITEM, SortFields.ID,
                        aidPackageItemService::getAllAidPackageItems,
                        aidPackageItemService::pageAidPackageItems)
        ));
    }

    //Delete
    @DeleteMapping("/{id}")
    public ResponseEntity<APIResponse<Object>> delete(@PathVariable UUID id) {

        aidPackageItemService.deleteAidPackageItem(id);

        return ResponseEntity.ok(
                new APIResponse<>(
                        HttpStatus.OK.value(),
                        "Aid package item deleted successfully",
                        null
                )
        );
    }
}