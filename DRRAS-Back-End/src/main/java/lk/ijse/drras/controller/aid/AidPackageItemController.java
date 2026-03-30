package lk.ijse.drras.controller.aid;

import jakarta.validation.Valid;
import lk.ijse.drras.dto.aid.aidpackageitem.*;
import lk.ijse.drras.service.aid.AidPackageItemService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/aid-package-items")
@RequiredArgsConstructor
public class AidPackageItemController {

    private final AidPackageItemService service;

    //Create item
    @PostMapping
    public AidPackageItemResponseDTO create(
            @Valid @RequestBody AidPackageItemCreateDTO dto
    ) {
        return service.create(dto);
    }

    //Update item
    @PutMapping("/{id}")
    public AidPackageItemResponseDTO update(
            @PathVariable String id,
            @Valid @RequestBody AidPackageItemUpdateDTO dto
    ) {
        return service.update(id, dto);
    }

    //Get item by id
    @GetMapping("/{id}")
    public AidPackageItemResponseDTO getById(@PathVariable String id) {
        return service.getById(id);
    }

    //Get all items
    @GetMapping
    public List<AidPackageItemResponseDTO> getAll() {
        return service.getAll();
    }

    //Delete item
    @DeleteMapping("/{id}")
    public void delete(@PathVariable String id) {
        service.delete(id);
    }

    //Get items of a package
    @GetMapping("/package/{aidPackageId}")
    public List<AidPackageItemResponseDTO> getByAidPackage(
            @PathVariable String aidPackageId
    ) {
        return service.getByAidPackage(aidPackageId);
    }
}