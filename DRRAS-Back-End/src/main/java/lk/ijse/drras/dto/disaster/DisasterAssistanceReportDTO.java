package lk.ijse.drras.dto.disaster;

import lombok.Data;

import java.util.List;

@Data
public class DisasterAssistanceReportDTO {

    private String disasterEventId;
    private int declaredHeadcount;
    private int registeredIndividuals;
    private int familyHouseholds;
    private int singlePersonHouseholds;
    private int children;
    private int dependants;
    private int residents;
    private int nonResidents;
    private int unknownResidency;
    private int verifiedIdentities;
    private int pendingIdentities;
    private int verifiedHouseholds;
    private int pendingHouseholds;
    private int exactLocations;
    private int approximateLocations;
    private int unknownLocations;
    private int disasterAreaLocations;
    private List<ResourceQuantityDTO> delivered;
    private List<ResourceQuantityDTO> writtenOff;
}
