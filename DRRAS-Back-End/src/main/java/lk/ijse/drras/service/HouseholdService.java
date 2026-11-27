package lk.ijse.drras.service;

import lk.ijse.drras.dto.CloseMembershipDTO;
import lk.ijse.drras.dto.HouseholdDTO;
import lk.ijse.drras.dto.HouseholdMemberDTO;
import lk.ijse.drras.dto.VerificationEventDTO;
import lk.ijse.drras.dto.VerificationUpdateDTO;

import java.util.List;
import java.util.UUID;

public interface HouseholdService {

    HouseholdDTO createHousehold(HouseholdDTO dto);

    HouseholdDTO getHousehold(UUID id);

    HouseholdMemberDTO addMember(UUID householdId, HouseholdMemberDTO dto);

    HouseholdMemberDTO closeMembership(UUID householdId, UUID memberId, CloseMembershipDTO dto);

    List<HouseholdMemberDTO> getMembers(UUID householdId);

    VerificationEventDTO verifyComposition(UUID householdId, VerificationUpdateDTO dto);

    List<VerificationEventDTO> getCompositionHistory(UUID householdId);
}
