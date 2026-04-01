package lk.ijse.drras.service.rescue.impl;

import lombok.RequiredArgsConstructor;
import lk.ijse.drras.dto.rescue.rescueteammember.*;
import lk.ijse.drras.entity.rescue.RescueTeamMember;
import lk.ijse.drras.mapper.rescue.RescueTeamMemberMapper;
import lk.ijse.drras.repository.rescue.RescueTeamMemberRepository;
import lk.ijse.drras.service.rescue.RescueTeamMemberService;
import lk.ijse.drras.util.IdGenerator;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RescueTeamMemberServiceImpl implements RescueTeamMemberService {

    private final RescueTeamMemberRepository repository;
    private final RescueTeamMemberMapper mapper;
    private final IdGenerator idGenerator;

    //Create new team member
    @Override
    public RescueTeamMemberResponseDTO createMember(RescueTeamMemberCreateDTO dto) {

        //Map DTO to entity
        RescueTeamMember member = mapper.toEntity(dto);

        //Generate ID
        member.setId(idGenerator.generate("rescue_team_member", "RTM"));

        //Save member
        repository.save(member);

        //Return response
        return mapper.toResponse(member);
    }


    //Update existing member
    @Override
    public RescueTeamMemberResponseDTO updateMember(String id, RescueTeamMemberUpdateDTO dto) {

        //Find member
        RescueTeamMember member = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Rescue team member not found"));

        //Update entity
        mapper.updateEntity(member, dto);

        //Save updated member
        repository.save(member);

        return mapper.toResponse(member);
    }


    //Get member by ID
    @Override
    public RescueTeamMemberResponseDTO getMemberById(String id) {

        RescueTeamMember member = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Rescue team member not found"));

        return mapper.toResponse(member);
    }


    //Get all members
    @Override
    public List<RescueTeamMemberResponseDTO> getAllMembers() {

        List<RescueTeamMember> members = repository.findAll();

        return mapper.toResponseList(members);
    }


    //Get members by team
    @Override
    public List<RescueTeamMemberResponseDTO> getMembersByTeam(String teamId) {

        List<RescueTeamMember> members = repository.findByRescueTeam_Id(teamId);

        return mapper.toResponseList(members);
    }


    //Delete member
    @Override
    public void deleteMember(String id) {

        RescueTeamMember member = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Rescue team member not found"));

        repository.delete(member);
    }
}