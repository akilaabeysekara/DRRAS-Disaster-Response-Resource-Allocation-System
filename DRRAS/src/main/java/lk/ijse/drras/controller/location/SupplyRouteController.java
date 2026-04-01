package lk.ijse.drras.controller.location;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lk.ijse.drras.dto.location.supplyroute.*;
import lk.ijse.drras.service.location.SupplyRouteService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/supply-routes")
@RequiredArgsConstructor
public class SupplyRouteController {

    private final SupplyRouteService service;

    //Create supply route
    @PostMapping
    public SupplyRouteResponseDTO create(
            @Valid @RequestBody SupplyRouteCreateDTO dto
    ){
        return service.createSupplyRoute(dto);
    }

    //Update supply route
    @PutMapping("/{id}")
    public SupplyRouteResponseDTO update(
            @PathVariable String id,
            @Valid @RequestBody SupplyRouteUpdateDTO dto
    ){
        return service.updateSupplyRoute(id,dto);
    }

    //Get route by id
    @GetMapping("/{id}")
    public SupplyRouteResponseDTO get(
            @PathVariable String id
    ){
        return service.getSupplyRoute(id);
    }

    //Get all routes
    @GetMapping
    public List<SupplyRouteResponseDTO> getAll(){
        return service.getAllSupplyRoutes();
    }

    //Delete route
    @DeleteMapping("/{id}")
    public void delete(
            @PathVariable String id
    ){
        service.deleteSupplyRoute(id);
    }
}