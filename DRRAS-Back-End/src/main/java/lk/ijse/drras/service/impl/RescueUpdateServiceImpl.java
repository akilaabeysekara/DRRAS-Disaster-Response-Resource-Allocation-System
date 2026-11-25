package lk.ijse.drras.service.impl;

import lk.ijse.drras.dto.RescueUpdateDTO;
import lk.ijse.drras.entity.RescueMission;
import lk.ijse.drras.entity.RescueUpdate;
import lk.ijse.drras.exception.ResourceNotFoundException;
import lk.ijse.drras.repository.RescueMissionRepository;
import lk.ijse.drras.repository.RescueUpdateRepository;
import lk.ijse.drras.service.RescueUpdateService;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RescueUpdateServiceImpl implements RescueUpdateService {

    private final RescueUpdateRepository rescueUpdateRepository;
    private final RescueMissionRepository rescueMissionRepository;
    private final ModelMapper modelMapper;

    @Override
    public void saveRescueUpdate(RescueUpdateDTO dto) {

        RescueUpdate rescueUpdate = modelMapper.map(dto, RescueUpdate.class);


        RescueMission rescueMission = rescueMissionRepository.findById(UUID.fromString(dto.getRescueMissionId()))
                .orElseThrow(() -> new ResourceNotFoundException("Rescue Mission Not Found"));

        rescueUpdate.setRescueMission(rescueMission);

        rescueUpdateRepository.save(rescueUpdate);
    }

    @Override
    public void updateRescueUpdate(UUID id, RescueUpdateDTO dto) {

        RescueUpdate rescueUpdate = rescueUpdateRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Rescue Update Not Found"));

        rescueUpdate.setMessage(dto.getMessage());

        RescueMission rescueMission = rescueMissionRepository.findById(UUID.fromString(dto.getRescueMissionId()))
                .orElseThrow(() -> new ResourceNotFoundException("Rescue Mission Not Found"));

        rescueUpdate.setRescueMission(rescueMission);

        rescueUpdateRepository.save(rescueUpdate);
    }

    @Override
    public void deleteRescueUpdate(UUID id) {

        rescueUpdateRepository.deleteById(id);
    }

    @Override
    public RescueUpdateDTO getSelectedRescueUpdate(UUID id) {

        RescueUpdate rescueUpdate = rescueUpdateRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Rescue Update Not Found"));

        RescueUpdateDTO dto = modelMapper.map(rescueUpdate, RescueUpdateDTO.class);

        dto.setRescueMissionId(rescueUpdate.getRescueMission().getId().toString());

        return dto;
    }

    @Override
    public List<RescueUpdateDTO> getAllRescueUpdates() {

        return rescueUpdateRepository.findAll()
                .stream()
                .map(rescueUpdate -> {

                    RescueUpdateDTO dto = modelMapper.map(rescueUpdate, RescueUpdateDTO.class);

                    dto.setRescueMissionId(rescueUpdate.getRescueMission().getId().toString());

                    return dto;
                })
                .toList();
    }
}