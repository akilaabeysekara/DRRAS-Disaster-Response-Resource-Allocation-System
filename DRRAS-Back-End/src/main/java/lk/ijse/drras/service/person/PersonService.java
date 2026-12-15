package lk.ijse.drras.service.person;

import lk.ijse.drras.dto.person.DisasterResidencyDTO;
import lk.ijse.drras.dto.victim.LinkPersonDTO;
import lk.ijse.drras.dto.person.PersonDTO;
import lk.ijse.drras.dto.person.PersonMatchDTO;
import lk.ijse.drras.dto.person.ResidencyEventDTO;
import lk.ijse.drras.dto.person.VerificationEventDTO;
import lk.ijse.drras.dto.person.VerificationUpdateDTO;

import java.util.List;
import java.util.UUID;

public interface PersonService {

    PersonDTO addToRequest(UUID requestId, PersonDTO dto);

    PersonDTO linkToRequest(UUID requestId, LinkPersonDTO dto);

    PersonDTO updatePerson(UUID id, PersonDTO dto);

    PersonDTO getPerson(UUID id);

    List<PersonDTO> getPeopleForRequest(UUID requestId);

    VerificationEventDTO verifyIdentity(UUID personId, VerificationUpdateDTO dto);

    List<VerificationEventDTO> getIdentityHistory(UUID personId);

    DisasterResidencyDTO recordResidency(UUID personId, DisasterResidencyDTO dto);

    List<DisasterResidencyDTO> getResidencies(UUID personId);

    List<ResidencyEventDTO> getResidencyHistory(UUID personId);

    List<PersonMatchDTO> findPossibleMatches(UUID disasterEventId, String phone, String name);
}
