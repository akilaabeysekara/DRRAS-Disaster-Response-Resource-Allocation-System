package lk.ijse.drras.mapper.rescue;

import lk.ijse.drras.dto.rescue.rescueteammember.RescueTeamMemberCreateDTO;
import lk.ijse.drras.dto.rescue.rescueteammember.RescueTeamMemberUpdateDTO;
import lk.ijse.drras.dto.rescue.rescueteammember.RescueTeamMemberInternalDTO;
import lk.ijse.drras.dto.rescue.rescueteammember.RescueTeamMemberResponseDTO;
import lk.ijse.drras.entity.rescue.RescueTeam;
import lk.ijse.drras.entity.rescue.RescueTeamMember;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class RescueTeamMemberMapper {

    // RequestDTO >>>> Entity

    public RescueTeamMember toEntity(RescueTeamMemberCreateDTO dto) {

        RescueTeamMember member = new RescueTeamMember();

        member.setName(dto.getName());
        member.setPhone(dto.getPhone());
        member.setRole(dto.getRole());

        if (dto.getRescueTeamId() != null) {
            RescueTeam team = new RescueTeam();
            team.setId(dto.getRescueTeamId());
            member.setRescueTeam(team);
        }

        return member;
    }


    // Entity >>>> ResponseDTO

    public RescueTeamMemberResponseDTO toResponse(RescueTeamMember member) {

        RescueTeamMemberResponseDTO dto = new RescueTeamMemberResponseDTO();

        dto.setId(member.getId());
        dto.setName(member.getName());
        dto.setPhone(member.getPhone());
        dto.setRole(member.getRole());

        if (member.getRescueTeam() != null) {
            dto.setRescueTeamId(member.getRescueTeam().getId());
        }

        dto.setCreatedAt(member.getCreatedAt());
        dto.setUpdatedAt(member.getUpdatedAt());

        return dto;
    }


    // Entity >>>> Internal DTO

    public RescueTeamMemberInternalDTO toDTO(RescueTeamMember member) {

        RescueTeamMemberInternalDTO dto = new RescueTeamMemberInternalDTO();

        dto.setId(member.getId());
        dto.setName(member.getName());
        dto.setPhone(member.getPhone());
        dto.setRole(member.getRole());

        if (member.getRescueTeam() != null) {
            dto.setRescueTeamId(member.getRescueTeam().getId());
        }

        return dto;
    }


    // UpdateDTO >>>> Entity

    public void updateEntity(RescueTeamMember member, RescueTeamMemberUpdateDTO dto) {

        if (dto.getName() != null) {
            member.setName(dto.getName());
        }

        if (dto.getPhone() != null) {
            member.setPhone(dto.getPhone());
        }

        if (dto.getRole() != null) {
            member.setRole(dto.getRole());
        }

        if (dto.getRescueTeamId() != null) {
            RescueTeam team = new RescueTeam();
            team.setId(dto.getRescueTeamId());
            member.setRescueTeam(team);
        }
    }


    // Entity List >>>> ResponseDTO List

    public List<RescueTeamMemberResponseDTO> toResponseList(List<RescueTeamMember> members) {
        return members.stream()
                .map(this::toResponse)
                .toList();
    }
}