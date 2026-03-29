package lk.ijse.drras.dto.disaster.disasterzone;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class DisasterZoneInternalDTO {

    private String id;

    private String zoneName;

    private String description;

    private String disasterEventId;

    private String locationId;

    private List<String> victimRequestIds;

    private List<String> resourceRequestIds;

}