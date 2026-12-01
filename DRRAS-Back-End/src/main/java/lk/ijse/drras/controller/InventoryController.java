package lk.ijse.drras.controller;

import jakarta.validation.Valid;
import lk.ijse.drras.dto.InventoryDTO;
import lk.ijse.drras.dto.InventoryMapMarkerDTO;
import lk.ijse.drras.service.GeoMapService;
import lk.ijse.drras.service.InventoryService;
import lk.ijse.drras.service.geo.GeoQueryLimits;
import lk.ijse.drras.util.APIResponse;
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
    public ResponseEntity<APIResponse<List<InventoryDTO>>> getLowStock(@RequestParam Integer threshold) {

        return ResponseEntity.ok(
                new APIResponse<>(
                        HttpStatus.OK.value(),
                        "Low-stock inventory retrieved successfully",
                        inventoryService.getLowStock(threshold)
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
    public ResponseEntity<APIResponse<List<InventoryDTO>>> getAllInventory(
            @RequestParam(required = false) UUID resourceId) {

        return ResponseEntity.ok(
                new APIResponse<>(
                        HttpStatus.OK.value(),
                        "Inventory list retrieved successfully",
                        inventoryService.getAllInventory(resourceId)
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