package lk.ijse.drras.service.location;

import lk.ijse.drras.dto.location.supplyroute.*;

import java.util.List;

public interface SupplyRouteService {

    //Create supply route
    SupplyRouteResponseDTO createSupplyRoute(SupplyRouteCreateDTO dto);

    //Update supply route
    SupplyRouteResponseDTO updateSupplyRoute(String id, SupplyRouteUpdateDTO dto);

    //Get route by id
    SupplyRouteResponseDTO getSupplyRoute(String id);

    //Get all routes
    List<SupplyRouteResponseDTO> getAllSupplyRoutes();

    //Delete route
    void deleteSupplyRoute(String id);
}