package lk.ijse.drras.service.rescue.impl;

import lombok.RequiredArgsConstructor;
import lk.ijse.drras.dto.rescue.rescueupdate.RescueUpdateCreateDTO;
import lk.ijse.drras.dto.rescue.rescueupdate.RescueUpdateResponseDTO;
import lk.ijse.drras.entity.location.GeoLocation;
import lk.ijse.drras.entity.rescue.RescueMission;
import lk.ijse.drras.entity.rescue.RescueUpdate;
import lk.ijse.drras.mapper.rescue.RescueUpdateMapper;
import lk.ijse.drras.repository.location.GeoLocationRepository;
import lk.ijse.drras.repository.rescue.RescueMissionRepository;
import lk.ijse.drras.repository.rescue.RescueUpdateRepository;
import lk.ijse.drras.service.rescue.RescueUpdateService;
import lk.ijse.drras.util.IdGenerator;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RescueUpdateServiceImpl implements RescueUpdateService {

    private final RescueUpdateRepository rescueUpdateRepository;
    private final GeoLocationRepository geoLocationRepository;
    private final RescueMissionRepository rescueMissionRepository;
    private final RescueUpdateMapper mapper;
    private final IdGenerator idGenerator;

    //Create rescue update
    @Override
    public RescueUpdateResponseDTO createRescueUpdate(RescueUpdateCreateDTO dto) {

        //Generate ID
        String id = idGenerator.generate("rescue_update", "RUP");

        //Find location
        GeoLocation location = geoLocationRepository.findById(dto.getLocationId())
                .orElseThrow(() -> new RuntimeException("Location not found"));

        //Find rescue mission
        RescueMission mission = rescueMissionRepository.findById(dto.getRescueMissionId())
                .orElseThrow(() -> new RuntimeException("Rescue mission not found"));

        //Map DTO to entity
        RescueUpdate entity = mapper.toEntity(dto, location, mission, id);

        //Save update
        RescueUpdate saved = rescueUpdateRepository.save(entity);

        //Return response
        return mapper.toResponseDTO(saved);
    }

    //Get update by id
    @Override
    public RescueUpdateResponseDTO getRescueUpdateById(String id) {

        RescueUpdate update = rescueUpdateRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Rescue update not found"));

        return mapper.toResponseDTO(update);
    }

    //Get all updates
    @Override
    public List<RescueUpdateResponseDTO> getAllRescueUpdates() {

        return mapper.toResponseDTOList(rescueUpdateRepository.findAll());
    }

    //Get updates by mission
    @Override
    public List<RescueUpdateResponseDTO> getUpdatesByMission(String missionId) {

        return mapper.toResponseDTOList(
                rescueUpdateRepository.findByRescueMissionId(missionId)
        );
    }
}