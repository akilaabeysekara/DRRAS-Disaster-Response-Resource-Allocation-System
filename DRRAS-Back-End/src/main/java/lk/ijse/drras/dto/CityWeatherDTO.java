package lk.ijse.drras.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CityWeatherDTO {

    private String city;
    private String district;
    private String province;
    private Double temperature;
    private Double rainfall;
    private Double windSpeed;
    private Double humidity;
    private LocalDateTime recordedAt;
}
