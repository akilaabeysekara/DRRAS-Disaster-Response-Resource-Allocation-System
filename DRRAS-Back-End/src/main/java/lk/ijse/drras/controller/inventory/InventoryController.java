package lk.ijse.drras.controller.inventory;
import lk.ijse.drras.controller.Pages;


import jakarta.validation.Valid;
import lk.ijse.drras.dto.inventory.InventoryDTO;
import lk.ijse.drras.dto.geo.InventoryMapMarkerDTO;
import lk.ijse.drras.service.geo.GeoMapService;
import lk.ijse.drras.service.inventory.InventoryService;
import lk.ijse.drras.service.geo.GeoQueryLimits;
import lk.ijse.drras.util.APIResponse;
import lk.ijse.drras.util.SortFields;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.EnumSet;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/inventory")
@RequiredArgsConstructor
public class InventoryController {

    private final InventoryService inventoryService;
    private final GeoMapService geoMapService;

    //Create
    @PostMapping
    public ResponseEntity<APIResponse<InventoryDTO>> createInventory(@Valid @RequestBody InventoryDTO dto) {

        return ResponseEntity.ok(
                new APIResponse<>(
                        HttpStatus.OK.value(),
                        "Inventory created successfully",
                        inventoryService.createInventory(dto)
                )
        );
    }

    //Update
    @PutMapping("/{id}")
    public ResponseEntity<APIResponse<InventoryDTO>> updateInventory(
            @PathVariable UUID id,
            @Valid @RequestBody InventoryDTO dto) {

        return ResponseEntity.ok(
                new APIResponse<>(
                        HttpStatus.OK.value(),
                        "Inventory updated successfully",
                        inventoryService.updateInventory(id, dto)
                )
        );
    }

    @GetMapping("/nearby")
    public ResponseEntity<APIResponse<List<InventoryMapMarkerDTO>>> nearby(
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size,
            @RequestParam(required = false) String district,
            @RequestParam(required = false) String province,
            @RequestParam(required = false) Double minLatitude,
            @RequestParam(required = false) Double maxLatitude,
            @RequestParam(required = false) Double minLongitude,
            @RequestParam(required = false) Double maxLongitude,
            @RequestParam(required = false) Double latitude,
            @RequestParam(required = false) Double longitude,
            @RequestParam(required = false) Double radiusKm
    ) {
        return ResponseEntity.ok(new APIResponse<>(
                HttpStatus.OK.value(),
                "Nearby inventory retrieved successfully",
                geoMapService.inventory(GeoQueryLimits.parse(
                        page, size, null, null, district, province, null, null,
                        minLatitude, maxLatitude, minLongitude, maxLongitude, latitude, longitude, radiusKm,
                        EnumSet.of(GeoQueryLimits.Filter.DISTRICT, GeoQueryLimits.Filter.PROVINCE)
                ))
        ));
    }

    @GetMapping("/low-stock")
    public ResponseEntity<APIResponse<?>> getLowStock(
            @RequestParam Integer threshold,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size,
            @RequestParam(required = false) String sort) {

        return ResponseEntity.ok(
                new APIResponse<>(
                        HttpStatus.OK.value(),
                        "Low-stock inventory retrieved successfully",
                        Pages.list(page, size, sort, SortFields.INVENTORY, SortFields.ID,
                                () -> inventoryService.getLowStock(threshold),
                                pageable -> inventoryService.pageLowStock(threshold, pageable))
                )
        );
    }

    //Get by ID
    @GetMapping("/{id}")
    public ResponseEntity<APIResponse<InventoryDTO>> getInventoryById(@PathVariable UUID id) {

        return ResponseEntity.ok(
                new APIResponse<>(
                        HttpStatus.OK.value(),
                        "Inventory retrieved successfully",
                        inventoryService.getInventoryById(id)
                )
        );
    }

    //Get all
    @GetMapping
    public ResponseEntity<APIResponse<?>> getAllInventory(
            @RequestParam(required = false) UUID resourceId,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size,
            @RequestParam(required = false) String sort) {

        return ResponseEntity.ok(
                new APIResponse<>(
                        HttpStatus.OK.value(),
                        "Inventory list retrieved successfully",
                        Pages.list(page, size, sort, SortFields.INVENTORY, SortFields.ID,
                                () -> inventoryService.getAllInventory(resourceId),
                                pageable -> inventoryService.pageInventory(resourceId, pageable))
                )
        );
    }

    //Delete
    @DeleteMapping("/{id}")
    public ResponseEntity<APIResponse<Object>> deleteInventory(@PathVariable UUID id) {

        inventoryService.deleteInventory(id);

        return ResponseEntity.ok(
                new APIResponse<>(
                        HttpStatus.OK.value(),
                        "Inventory deleted successfully",
                        null
                )
        );
    }
}