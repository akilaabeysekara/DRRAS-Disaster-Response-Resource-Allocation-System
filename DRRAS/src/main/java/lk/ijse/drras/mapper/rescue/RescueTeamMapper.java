package lk.ijse.drras.mapper.rescue;

import lk.ijse.drras.dto.rescue.rescueteam.RescueTeamInternalDTO;
import lk.ijse.drras.dto.rescue.rescueteam.RescueTeamCreateDTO;
import lk.ijse.drras.dto.rescue.rescueteam.RescueTeamUpdateDTO;
import lk.ijse.drras.dto.rescue.rescueteam.RescueTeamResponseDTO;
import lk.ijse.drras.entity.rescue.RescueTeam;
import lk.ijse.drras.entity.user.User;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class RescueTeamMapper {

    // RequestDTO >>> Entity

    public RescueTeam toEntity(RescueTeamCreateDTO dto) {

        RescueTeam team = new RescueTeam();

        team.setTeamName(dto.getTeamName());
        team.setOrganizationName(dto.getOrganizationName());
        team.setPhoneNumber(dto.getPhoneNumber());
        team.setTeamType(dto.getTeamType());

        if (dto.getUserId() != null) {
            User user = new User();
            user.setId(dto.getUserId());
            team.setUser(user);
        }

        return team;
    }


    // Entity >>> ResponseDTO

    public RescueTeamResponseDTO toResponse(RescueTeam team) {

        RescueTeamResponseDTO dto = new RescueTeamResponseDTO();

        dto.setId(team.getId());
        dto.setTeamName(team.getTeamName());
        dto.setOrganizationName(team.getOrganizationName());
        dto.setPhoneNumber(team.getPhoneNumber());
        dto.setTeamType(team.getTeamType());

        if (team.getUser() != null) {
            dto.setUserId(team.getUser().getId());
        }

        if (team.getAssignedRequests() != null) {
            dto.setAssignedRequestCount(team.getAssignedRequests().size());
        } else {
            dto.setAssignedRequestCount(0);
        }

        if (team.getVolunteers() != null) {
            dto.setVolunteerCount(team.getVolunteers().size());
        } else {
            dto.setVolunteerCount(0);
        }

        if (team.getTeamMembers() != null) {
            dto.setMemberCount(team.getTeamMembers().size());
        } else {
            dto.setMemberCount(0);
        }

        if (team.getTasks() != null) {
            dto.setTaskCount(team.getTasks().size());
        } else {
            dto.setTaskCount(0);
        }

        dto.setCreatedAt(team.getCreatedAt());
        dto.setUpdatedAt(team.getUpdatedAt());

        return dto;
    }


    // Entity >>> Internal DTO

    public RescueTeamInternalDTO toDTO(RescueTeam team) {

        RescueTeamInternalDTO dto = new RescueTeamInternalDTO();

        dto.setId(team.getId());
        dto.setTeamName(team.getTeamName());
        dto.setOrganizationName(team.getOrganizationName());
        dto.setPhoneNumber(team.getPhoneNumber());
        dto.setTeamType(team.getTeamType());

        if (team.getUser() != null) {
            dto.setUserId(team.getUser().getId());
        }

        dto.setCreatedAt(team.getCreatedAt());
        dto.setUpdatedAt(team.getUpdatedAt());

        return dto;
    }


    // UpdateDTO >>> Entity

    public void updateEntity(RescueTeam team, RescueTeamUpdateDTO dto) {

        if (dto.getTeamName() != null) {
            team.setTeamName(dto.getTeamName());
        }

        if (dto.getOrganizationName() != null) {
            team.setOrganizationName(dto.getOrganizationName());
        }

        if (dto.getPhoneNumber() != null) {
            team.setPhoneNumber(dto.getPhoneNumber());
        }

        if (dto.getTeamType() != null) {
            team.setTeamType(dto.getTeamType());
        }

        if (dto.getUserId() != null) {
            User user = new User();
            user.setId(dto.getUserId());
            team.setUser(user);
        }
    }


    // List<Entity> >>> List<ResponseDTO>

    public List<RescueTeamResponseDTO> toResponseList(List<RescueTeam> teams) {
        return teams.stream()
                .map(this::toResponse)
                .toList();
    }
}