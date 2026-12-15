package lk.ijse.drras.service.person;

import lk.ijse.drras.dto.person.CloseMembershipDTO;
import lk.ijse.drras.dto.person.HouseholdDTO;
import lk.ijse.drras.dto.person.HouseholdMemberDTO;
import lk.ijse.drras.dto.person.VerificationEventDTO;
import lk.ijse.drras.dto.person.VerificationUpdateDTO;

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
