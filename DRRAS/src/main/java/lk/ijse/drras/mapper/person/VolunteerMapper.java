package lk.ijse.drras.mapper.person;

import lk.ijse.drras.dto.person.volunteer.VolunteerInternalDTO;
import lk.ijse.drras.dto.person.volunteer.VolunteerCreateDTO;
import lk.ijse.drras.dto.person.volunteer.VolunteerUpdateDTO;
import lk.ijse.drras.dto.person.volunteer.VolunteerResponseDTO;
import lk.ijse.drras.entity.person.Volunteer;
import lk.ijse.drras.entity.rescue.RescueTeam;
import lk.ijse.drras.entity.user.User;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class VolunteerMapper {

    // RequestDTO >>> Entity

    public Volunteer toEntity(VolunteerCreateDTO dto) {

        Volunteer volunteer = new Volunteer();

        volunteer.setFullName(dto.getFullName());
        volunteer.setPhone(dto.getPhone());
        volunteer.setEmail(dto.getEmail());
        volunteer.setExperience(dto.getExperience());

        if (dto.getRescueTeamId() != null) {
            RescueTeam team = new RescueTeam();
            team.setId(dto.getRescueTeamId());
            volunteer.setRescueTeam(team);
        }

        if (dto.getUserId() != null) {
            User user = new User();
            user.setId(dto.getUserId());
            volunteer.setUser(user);
        }

        return volunteer;
    }


    // Entity >>> ResponseDTO

    public VolunteerResponseDTO toResponseDTO(Volunteer volunteer) {

        VolunteerResponseDTO dto = new VolunteerResponseDTO();

        dto.setId(volunteer.getId());
        dto.setFullName(volunteer.getFullName());
        dto.setPhone(volunteer.getPhone());
        dto.setEmail(volunteer.getEmail());
        dto.setExperience(volunteer.getExperience());
        dto.setApproved(volunteer.getApproved());

        if (volunteer.getRescueTeam() != null) {
            dto.setRescueTeamId(volunteer.getRescueTeam().getId());
        }

        if (volunteer.getUser() != null) {
            dto.setUserId(volunteer.getUser().getId());
        }

        dto.setCreatedAt(volunteer.getCreatedAt());
        dto.setUpdatedAt(volunteer.getUpdatedAt());

        return dto;
    }


    // Entity >>> Internal DTO

    public VolunteerInternalDTO toInternalDTO(Volunteer volunteer) {

        VolunteerInternalDTO dto = new VolunteerInternalDTO();

        dto.setId(volunteer.getId());
        dto.setFullName(volunteer.getFullName());
        dto.setPhone(volunteer.getPhone());
        dto.setEmail(volunteer.getEmail());
        dto.setExperience(volunteer.getExperience());
        dto.setApproved(volunteer.getApproved());

        if (volunteer.getRescueTeam() != null) {
            dto.setRescueTeamId(volunteer.getRescueTeam().getId());
        }

        if (volunteer.getUser() != null) {
            dto.setUserId(volunteer.getUser().getId());
        }

        return dto;
    }


    // UpdateDTO >>> Entity

    public void updateEntity(VolunteerUpdateDTO dto, Volunteer volunteer) {

        if (dto.getFullName() != null) {
            volunteer.setFullName(dto.getFullName());
        }

        if (dto.getPhone() != null) {
            volunteer.setPhone(dto.getPhone());
        }

        if (dto.getEmail() != null) {
            volunteer.setEmail(dto.getEmail());
        }

        if (dto.getExperience() != null) {
            volunteer.setExperience(dto.getExperience());
        }

        if (dto.getApproved() != null) {
            volunteer.setApproved(dto.getApproved());
        }

        if (dto.getRescueTeamId() != null) {
            RescueTeam team = new RescueTeam();
            team.setId(dto.getRescueTeamId());
            volunteer.setRescueTeam(team);
        }
    }


    // Entity List >>> ResponseDTO List
    public List<VolunteerResponseDTO> toResponseDTOList(List<Volunteer> volunteers) {
        return volunteers.stream()
                .map(this::toResponseDTO)
                .collect(Collectors.toList());
    }
}