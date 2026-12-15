package lk.ijse.drras.service.rescue.impl;

import lk.ijse.drras.dto.rescue.RescueUpdateDTO;
import lk.ijse.drras.entity.rescue.RescueMission;
import lk.ijse.drras.entity.rescue.RescueUpdate;
import lk.ijse.drras.exception.CustomException;
import lk.ijse.drras.exception.ResourceNotFoundException;
import lk.ijse.drras.repository.rescue.RescueMissionRepository;
import lk.ijse.drras.repository.rescue.RescueUpdateRepository;
import lk.ijse.drras.service.rescue.RescueUpdateService;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import lk.ijse.drras.util.PageResponse;
import org.springframework.data.domain.Pageable;

@Service
@RequiredArgsConstructor
public class RescueUpdateServiceImpl implements RescueUpdateService {

    private final RescueUpdateRepository rescueUpdateRepository;
    private final RescueMissionRepository rescueMissionRepository;
    private final ModelMapper modelMapper;

    @Override
    @Transactional
    public void saveRescueUpdate(RescueUpdateDTO dto) {
        RescueMission rescueMission = rescueMissionRepository.findById(UUID.fromString(dto.getRescueMissionId()))
                .orElseThrow(() -> new ResourceNotFoundException("Rescue Mission Not Found"));
        requireActive(rescueMission);

        RescueUpdate rescueUpdate = new RescueUpdate();
        rescueUpdate.setMessage(requireMessage(dto.getMessage()));
        rescueUpdate.setRescueMission(rescueMission);
        rescueUpdateRepository.save(rescueUpdate);
    }

    @Override
    @Transactional
    public void updateRescueUpdate(UUID id, RescueUpdateDTO dto) {
        RescueUpdate rescueUpdate = rescueUpdateRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Rescue Update Not Found"));
        RescueMission rescueMission = rescueUpdate.getRescueMission();
        requireActive(rescueMission);
        if (dto.getRescueMissionId() != null
                && !dto.getRescueMissionId().equals(rescueMission.getId().toString())) {
            throw new CustomException("Rescue update cannot be moved to another mission");
        }
        rescueUpdate.setMessage(requireMessage(dto.getMessage()));
        rescueUpdateRepository.save(rescueUpdate);
    }

    @Override
    @Transactional
    public void deleteRescueUpdate(UUID id) {
        if (!rescueUpdateRepository.existsById(id)) {
            throw new ResourceNotFoundException("Rescue Update Not Found");
        }
        throw new CustomException("Rescue updates are part of the mission history and cannot be deleted");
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

    @Override
    @Transactional(readOnly = true)
    public PageResponse<RescueUpdateDTO> pageRescueUpdates(Pageable pageable) {
        return PageResponse.of(rescueUpdateRepository.findAll(pageable), rescueUpdate -> {
            RescueUpdateDTO dto = modelMapper.map(rescueUpdate, RescueUpdateDTO.class);
            dto.setRescueMissionId(rescueUpdate.getRescueMission().getId().toString());
            return dto;
        });
    }

    @Override
    @Transactional(readOnly = true)
    public List<RescueUpdateDTO> getUpdatesForMission(UUID missionId) {
        if (!rescueMissionRepository.existsById(missionId)) {
            throw new ResourceNotFoundException("Rescue Mission Not Found");
        }
        return rescueUpdateRepository.findByRescueMission_IdOrderByCreatedAtAscIdAsc(missionId)
                .stream()
                .map(rescueUpdate -> {
                    RescueUpdateDTO dto = modelMapper.map(rescueUpdate, RescueUpdateDTO.class);
                    dto.setRescueMissionId(rescueUpdate.getRescueMission().getId().toString());
                    return dto;
                })
                .toList();
    }

    private static void requireActive(RescueMission mission) {
        if (mission.getStatus() == null || !mission.getStatus().isActive()) {
            throw new CustomException("Progress updates are closed for a finished rescue mission");
        }
    }

    private static String requireMessage(String message) {
        if (message == null || message.isBlank()) {
            throw new CustomException("Message is required");
        }
        return message.trim();
    }
}