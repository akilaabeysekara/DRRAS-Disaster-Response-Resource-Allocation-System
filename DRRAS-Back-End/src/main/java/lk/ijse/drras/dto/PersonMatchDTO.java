package lk.ijse.drras.dto;

import lk.ijse.drras.enums.VerificationStatus;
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
