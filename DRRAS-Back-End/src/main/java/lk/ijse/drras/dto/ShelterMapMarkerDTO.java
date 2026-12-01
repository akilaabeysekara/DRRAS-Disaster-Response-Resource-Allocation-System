package lk.ijse.drras.dto;

import lk.ijse.drras.enums.ShelterStatus;
import lombok.Data;

import java.util.UUID;

@Data
public class ShelterMapMarkerDTO {

    private UUID id;
    private Double latitude;
    private Double longitude;
    private String district;
    private String province;
    private ShelterStatus status;
    private Integer capacity;
    private Integer currentOccupancy;
    private Integer availableBeds;
}
