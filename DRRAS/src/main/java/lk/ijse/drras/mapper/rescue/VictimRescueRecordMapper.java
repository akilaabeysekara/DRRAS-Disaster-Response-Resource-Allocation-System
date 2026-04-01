package lk.ijse.drras.mapper.rescue;

import lk.ijse.drras.dto.rescue.victimrescuerecord.VictimRescueRecordCreateDTO;
import lk.ijse.drras.dto.rescue.victimrescuerecord.VictimRescueRecordUpdateDTO;
import lk.ijse.drras.dto.rescue.victimrescuerecord.VictimRescueRecordResponseDTO;
import lk.ijse.drras.dto.rescue.victimrescuerecord.VictimRescueRecordInternalDTO;
import lk.ijse.drras.entity.rescue.VictimRescueRecord;
import lk.ijse.drras.entity.rescue.RescueMission;
import lk.ijse.drras.entity.person.Recipient;
import lk.ijse.drras.entity.shelter.Shelter;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class VictimRescueRecordMapper {

    // CreateDTO >>>> Entity
    public VictimRescueRecord toEntity(VictimRescueRecordCreateDTO dto) {

        VictimRescueRecord record = new VictimRescueRecord();

        RescueMission mission = new RescueMission();
        mission.setId(dto.getRescueMissionId());

        Recipient recipient = new Recipient();
        recipient.setId(dto.getRecipientId());

        record.setRescueMission(mission);
        record.setRecipient(recipient);
        record.setRescuedCondition(dto.getRescuedCondition());
        record.setEvacuated(dto.getEvacuated());
        record.setRescuedAt(dto.getRescuedAt());

        if (dto.getShelterId() != null) {
            Shelter shelter = new Shelter();
            shelter.setId(dto.getShelterId());
            record.setShelter(shelter);
        }

        return record;
    }


    // Entity >>>> ResponseDTO
    public VictimRescueRecordResponseDTO toResponseDTO(VictimRescueRecord entity) {

        VictimRescueRecordResponseDTO dto = new VictimRescueRecordResponseDTO();

        dto.setId(entity.getId());

        if (entity.getRescueMission() != null) {
            dto.setRescueMissionId(entity.getRescueMission().getId());
        }

        if (entity.getRecipient() != null) {
            dto.setRecipientId(entity.getRecipient().getId());
        }

        dto.setRescuedCondition(entity.getRescuedCondition());
        dto.setEvacuated(entity.getEvacuated());

        if (entity.getRescuedAt() != null) {
            dto.setRescuedAt(entity.getRescuedAt().toString());
        }

        if (entity.getShelter() != null) {
            dto.setShelterId(entity.getShelter().getId());
        }

        if (entity.getCreatedAt() != null) {
            dto.setCreatedAt(entity.getCreatedAt().toString());
        }

        if (entity.getUpdatedAt() != null) {
            dto.setUpdatedAt(entity.getUpdatedAt().toString());
        }

        return dto;
    }


    // Entity >>>> InternalDTO
    public VictimRescueRecordInternalDTO toInternalDTO(VictimRescueRecord entity) {

        VictimRescueRecordInternalDTO dto = new VictimRescueRecordInternalDTO();

        dto.setId(entity.getId());

        if (entity.getRescueMission() != null) {
            dto.setRescueMissionId(entity.getRescueMission().getId());
        }

        if (entity.getRecipient() != null) {
            dto.setRecipientId(entity.getRecipient().getId());
        }

        dto.setRescuedCondition(entity.getRescuedCondition());
        dto.setEvacuated(entity.getEvacuated());
        dto.setRescuedAt(entity.getRescuedAt());

        if (entity.getShelter() != null) {
            dto.setShelterId(entity.getShelter().getId());
        }

        return dto;
    }


    // UpdateDTO >>>> Entity
    public void updateEntity(VictimRescueRecord entity, VictimRescueRecordUpdateDTO dto) {

        if (dto.getRescuedCondition() != null) {
            entity.setRescuedCondition(dto.getRescuedCondition());
        }

        if (dto.getEvacuated() != null) {
            entity.setEvacuated(dto.getEvacuated());
        }

        if (dto.getRescuedAt() != null) {
            entity.setRescuedAt(dto.getRescuedAt());
        }

        if (dto.getShelterId() != null) {
            Shelter shelter = new Shelter();
            shelter.setId(dto.getShelterId());
            entity.setShelter(shelter);
        }
    }


    // Entity List >>>> ResponseDTO List
    public List<VictimRescueRecordResponseDTO> toResponseDTOList(List<VictimRescueRecord> entities) {
        return entities.stream()
                .map(this::toResponseDTO)
                .collect(Collectors.toList());
    }


    // Entity List >>>> InternalDTO List
    public List<VictimRescueRecordInternalDTO> toInternalDTOList(List<VictimRescueRecord> entities) {
        return entities.stream()
                .map(this::toInternalDTO)
                .collect(Collectors.toList());
    }

}