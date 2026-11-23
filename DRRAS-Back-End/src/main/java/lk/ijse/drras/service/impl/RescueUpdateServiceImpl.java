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

@Service
@RequiredArgsConstructor
public class RescueUpdateServiceImpl implements RescueUpdateService {

    private final RescueUpdateRepository rescueUpdateRepository;
    private final RescueMissionRepository rescueMissionRepository;
    private final ModelMapper modelMapper;

    @Override
    public void saveRescueUpdate(RescueUpdateDTO dto) {

        RescueUpdate rescueUpdate = modelMapper.map(dto, RescueUpdate.class);

        //Generate ID
        String lastId = rescueUpdateRepository.findAll()
                .stream()
                .map(RescueUpdate::getId)
                .sorted()
                .reduce((first, second) -> second)
                .orElse(null);

        if (lastId == null) {
            rescueUpdate.setId("RUP001");
        } else {
            int lastNumber = Integer.parseInt(lastId.substring(3));
            rescueUpdate.setId(String.format("RUP%03d", lastNumber + 1));
        }

        RescueMission rescueMission = rescueMissionRepository.findById(dto.getRescueMissionId())
                .orElseThrow(() -> new ResourceNotFoundException("Rescue Mission Not Found"));

        rescueUpdate.setRescueMission(rescueMission);

        rescueUpdateRepository.save(rescueUpdate);
    }

    @Override
    public void updateRescueUpdate(String id, RescueUpdateDTO dto) {

        RescueUpdate rescueUpdate = rescueUpdateRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Rescue Update Not Found"));

        rescueUpdate.setMessage(dto.getMessage());

        RescueMission rescueMission = rescueMissionRepository.findById(dto.getRescueMissionId())
                .orElseThrow(() -> new ResourceNotFoundException("Rescue Mission Not Found"));

        rescueUpdate.setRescueMission(rescueMission);

        rescueUpdateRepository.save(rescueUpdate);
    }

    @Override
    public void deleteRescueUpdate(String id) {

        rescueUpdateRepository.deleteById(id);
    }

    @Override
    public RescueUpdateDTO getSelectedRescueUpdate(String id) {

        RescueUpdate rescueUpdate = rescueUpdateRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Rescue Update Not Found"));

        RescueUpdateDTO dto = modelMapper.map(rescueUpdate, RescueUpdateDTO.class);

        dto.setRescueMissionId(rescueUpdate.getRescueMission().getId());

        return dto;
    }

    @Override
    public List<RescueUpdateDTO> getAllRescueUpdates() {

        return rescueUpdateRepository.findAll()
                .stream()
                .map(rescueUpdate -> {

                    RescueUpdateDTO dto = modelMapper.map(rescueUpdate, RescueUpdateDTO.class);

                    dto.setRescueMissionId(rescueUpdate.getRescueMission().getId());

                    return dto;
                })
                .toList();
    }
}