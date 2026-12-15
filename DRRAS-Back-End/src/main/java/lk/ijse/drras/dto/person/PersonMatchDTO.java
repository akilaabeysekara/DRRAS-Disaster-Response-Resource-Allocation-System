package lk.ijse.drras.dto.person;

import lk.ijse.drras.enums.person.VerificationStatus;
import lombok.Data;

import java.util.List;

@Data
public class PersonMatchDTO {

    private String personId;
    private String name;
    private String phone;
    private VerificationStatus identityStatus;
    private List<String> victimRequestIds;
}
