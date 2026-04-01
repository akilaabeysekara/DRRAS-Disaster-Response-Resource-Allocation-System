package lk.ijse.drras.service.location.impl;

import lombok.RequiredArgsConstructor;
import lk.ijse.drras.dto.location.supplyroute.*;
import lk.ijse.drras.entity.location.GeoLocation;
import lk.ijse.drras.entity.location.SupplyRoute;
import lk.ijse.drras.entity.rescue.RescueVehicle;
import lk.ijse.drras.mapper.location.SupplyRouteMapper;
import lk.ijse.drras.repository.location.GeoLocationRepository;
import lk.ijse.drras.repository.location.SupplyRouteRepository;
import lk.ijse.drras.repository.rescue.RescueVehicleRepository;
import lk.ijse.drras.service.location.SupplyRouteService;
import lk.ijse.drras.util.IdGenerator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class SupplyRouteServiceImpl implements SupplyRouteService {

    private final SupplyRouteRepository repository;
    private final GeoLocationRepository geoLocationRepository;
    private final RescueVehicleRepository rescueVehicleRepository;
    private final SupplyRouteMapper mapper;
    private final IdGenerator idGenerator;

    //Create supply route
    @Override
    public SupplyRouteResponseDTO createSupplyRoute(SupplyRouteCreateDTO dto) {

        //Validate origin
        GeoLocation origin = geoLocationRepository.findById(dto.getOriginId())
                .orElseThrow(() -> new RuntimeException("Origin location not found"));

        //Validate destination
        GeoLocation destination = geoLocationRepository.findById(dto.getDestinationId())
                .orElseThrow(() -> new RuntimeException("Destination location not found"));

        //Validate vehicle
        RescueVehicle vehicle = rescueVehicleRepository.findById(dto.getVehicleId())
                .orElseThrow(() -> new RuntimeException("Vehicle not found"));

        //Convert dto to entity
        SupplyRoute entity = mapper.toEntity(dto);

        //Generate ID
        entity.setId(idGenerator.generate("supply_route","SRT"));

        entity.setOrigin(origin);
        entity.setDestination(destination);
        entity.setVehicle(vehicle);

        //Save route
        SupplyRoute saved = repository.save(entity);

        return mapper.toResponseDTO(saved);
    }

    //Update supply route
    @Override
    public SupplyRouteResponseDTO updateSupplyRoute(String id, SupplyRouteUpdateDTO dto) {

        SupplyRoute route = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Supply route not found"));

        //Update fields
        mapper.updateEntity(route, dto);

        //Validate new origin if changed
        if(dto.getOriginId()!=null){
            GeoLocation origin = geoLocationRepository.findById(dto.getOriginId())
                    .orElseThrow(() -> new RuntimeException("Origin location not found"));
            route.setOrigin(origin);
        }

        //Validate new destination
        if(dto.getDestinationId()!=null){
            GeoLocation destination = geoLocationRepository.findById(dto.getDestinationId())
                    .orElseThrow(() -> new RuntimeException("Destination location not found"));
            route.setDestination(destination);
        }

        //Validate new vehicle
        if(dto.getVehicleId()!=null){
            RescueVehicle vehicle = rescueVehicleRepository.findById(dto.getVehicleId())
                    .orElseThrow(() -> new RuntimeException("Vehicle not found"));
            route.setVehicle(vehicle);
        }

        SupplyRoute updated = repository.save(route);

        return mapper.toResponseDTO(updated);
    }

    //Get supply route by id
    @Override
    public SupplyRouteResponseDTO getSupplyRoute(String id) {

        SupplyRoute route = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Supply route not found"));

        return mapper.toResponseDTO(route);
    }

    //Get all supply routes
    @Override
    public List<SupplyRouteResponseDTO> getAllSupplyRoutes() {

        List<SupplyRoute> routes = repository.findAll();

        return mapper.toResponseDTOList(routes);
    }

    //Delete supply route
    @Override
    public void deleteSupplyRoute(String id) {

        if(!repository.existsById(id)){
            throw new RuntimeException("Supply route not found");
        }

        repository.deleteById(id);
    }
}