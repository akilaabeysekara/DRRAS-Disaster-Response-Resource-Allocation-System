package lk.ijse.drras.dto.location.geolocation;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class GeoLocationResponseDTO {

    private String id;
    private Double latitude;
    private Double longitude;
    private String address;
    private String district;
    private String province;
    private String country;
}