package lk.ijse.drras.dto.geo;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
public class GeoLocationEventDTO {

    private String id;
    private Double previousLatitude;
    private Double previousLongitude;
    private String previousAddress;
    private String previousDistrict;
    private String previousProvince;
    private Double newLatitude;
    private Double newLongitude;
    private String newAddress;
    private String newDistrict;
    private String newProvince;
    private String reason;
    private String geoLocationId;
    private UUID actorId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
