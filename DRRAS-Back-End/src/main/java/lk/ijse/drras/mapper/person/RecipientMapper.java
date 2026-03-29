package lk.ijse.drras.mapper.person;

import lk.ijse.drras.dto.person.recipient.RecipientCreateDTO;
import lk.ijse.drras.dto.person.recipient.RecipientUpdateDTO;
import lk.ijse.drras.dto.person.recipient.RecipientInternalDTO;
import lk.ijse.drras.dto.person.recipient.RecipientResponseDTO;
import lk.ijse.drras.entity.person.NationalRegistry;
import lk.ijse.drras.entity.person.Recipient;
import lk.ijse.drras.entity.user.User;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class RecipientMapper {


  //   RequestDTO >>>>  Entity
    
    public Recipient toEntity(RecipientCreateDTO dto) {

        Recipient recipient = new Recipient();

        recipient.setId(dto.getId());
        recipient.setCurrentAddress(dto.getCurrentAddress());
        recipient.setQrCodeId(dto.getQrCodeId());

        if (dto.getCitizenId() != null) {
            NationalRegistry citizen = new NationalRegistry();
            citizen.setNic(dto.getCitizenId());
            recipient.setCitizen(citizen);
        }

        if (dto.getUserId() != null) {
            User user = new User();
            user.setId(dto.getUserId());
            recipient.setUser(user);
        }

        return recipient;
    }


  //   Entity >>>> ResponseDTO

    public RecipientResponseDTO toResponse(Recipient recipient) {

        RecipientResponseDTO dto = new RecipientResponseDTO();

        dto.setId(recipient.getId());
        dto.setCurrentAddress(recipient.getCurrentAddress());
        dto.setQrCodeId(recipient.getQrCodeId());

        if (recipient.getCitizen() != null) {
            dto.setCitizenId(recipient.getCitizen().getNic());
        }

        if (recipient.getUser() != null) {
            dto.setUserId(recipient.getUser().getId());
        }

        if (recipient.getRequests() != null) {
            dto.setRequestCount(recipient.getRequests().size());
        } else {
            dto.setRequestCount(0);
        }

        if (recipient.getRescueRecords() != null) {
            dto.setRescueRecordCount(recipient.getRescueRecords().size());
        } else {
            dto.setRescueRecordCount(0);
        }

        dto.setCreatedAt(recipient.getCreatedAt());
        dto.setUpdatedAt(recipient.getUpdatedAt());

        return dto;
    }


//     Entity >>>> Internal DTO

    public RecipientInternalDTO toDTO(Recipient recipient) {

        RecipientInternalDTO dto = new RecipientInternalDTO();

        dto.setId(recipient.getId());
        dto.setCurrentAddress(recipient.getCurrentAddress());
        dto.setQrCodeId(recipient.getQrCodeId());

        if (recipient.getCitizen() != null) {
            dto.setCitizenId(recipient.getCitizen().getNic());
        }

        if (recipient.getUser() != null) {
            dto.setUserId(recipient.getUser().getId());
        }

        return dto;
    }



//     UpdateDTO >>>> Entity

    public void updateEntity(Recipient recipient, RecipientUpdateDTO dto) {

        if (dto.getCurrentAddress() != null) {
            recipient.setCurrentAddress(dto.getCurrentAddress());
        }

        if (dto.getQrCodeId() != null) {
            recipient.setQrCodeId(dto.getQrCodeId());
        }

        if (dto.getCitizenId() != null) {
            NationalRegistry citizen = new NationalRegistry();
            citizen.setNic(dto.getCitizenId());
            recipient.setCitizen(citizen);
        }

        if (dto.getUserId() != null) {
            User user = new User();
            user.setId(dto.getUserId());
            recipient.setUser(user);
        }
    }


    public List<RecipientResponseDTO> toResponseList(List<Recipient> recipients) {
        return recipients.stream()
                .map(this::toResponse)
                .toList();
    }
}