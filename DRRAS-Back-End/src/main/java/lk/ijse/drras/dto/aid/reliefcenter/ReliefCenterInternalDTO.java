package lk.ijse.drras.dto.aid.reliefcenter;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ReliefCenterInternalDTO {

    private String id;

    private String centerName;

    private Integer capacity;

    private String contactNumber;

    private String locationId;
}