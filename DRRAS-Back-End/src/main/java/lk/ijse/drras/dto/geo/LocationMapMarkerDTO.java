package lk.ijse.drras.dto.geo;

import lombok.Data;

import java.util.UUID;

@Data
public class LocationMapMarkerDTO {

    private UUID id;
    private Double latitude;
    private Double longitude;
    private String address;
    private String district;
    private String province;
    private long referenceCount;
}
