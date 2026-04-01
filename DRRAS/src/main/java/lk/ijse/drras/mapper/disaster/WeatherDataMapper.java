package lk.ijse.drras.mapper.disaster;

import lk.ijse.drras.dto.disaster.weatherdata.WeatherDataCreateDTO;
import lk.ijse.drras.dto.disaster.weatherdata.WeatherDataUpdateDTO;
import lk.ijse.drras.dto.disaster.weatherdata.WeatherDataInternalDTO;
import lk.ijse.drras.dto.disaster.weatherdata.WeatherDataResponseDTO;
import lk.ijse.drras.entity.disaster.DisasterEvent;
import lk.ijse.drras.entity.disaster.WeatherData;
import lk.ijse.drras.entity.location.GeoLocation;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class WeatherDataMapper {

    // RequestDTO >>>> Entity
    public WeatherData toEntity(WeatherDataCreateDTO dto,
                                DisasterEvent disasterEvent,
                                GeoLocation location) {

        WeatherData entity = new WeatherData();

        entity.setId(dto.getId());
        entity.setDisasterEvent(disasterEvent);
        entity.setLocation(location);

        entity.setTemperature(dto.getTemperature());
        entity.setRainfall(dto.getRainfall());
        entity.setWindSpeed(dto.getWindSpeed());
        entity.setHumidity(dto.getHumidity());
        entity.setPressure(dto.getPressure());
        entity.setRecordedAt(dto.getRecordedAt());

        return entity;
    }

    // UpdateDTO >>>> Entity
    public void updateEntity(WeatherDataUpdateDTO dto,
                             WeatherData entity,
                             DisasterEvent disasterEvent,
                             GeoLocation location) {

        if (disasterEvent != null) {
            entity.setDisasterEvent(disasterEvent);
        }

        if (location != null) {
            entity.setLocation(location);
        }

        if (dto.getTemperature() != null) {
            entity.setTemperature(dto.getTemperature());
        }

        if (dto.getRainfall() != null) {
            entity.setRainfall(dto.getRainfall());
        }

        if (dto.getWindSpeed() != null) {
            entity.setWindSpeed(dto.getWindSpeed());
        }

        if (dto.getHumidity() != null) {
            entity.setHumidity(dto.getHumidity());
        }

        if (dto.getPressure() != null) {
            entity.setPressure(dto.getPressure());
        }

        if (dto.getRecordedAt() != null) {
            entity.setRecordedAt(dto.getRecordedAt());
        }
    }

    // Entity >>>> ResponseDTO
    public WeatherDataResponseDTO toResponseDTO(WeatherData entity) {

        WeatherDataResponseDTO dto = new WeatherDataResponseDTO();

        dto.setId(entity.getId());
        dto.setDisasterEventId(entity.getDisasterEvent().getId());
        dto.setLocationId(entity.getLocation().getId());

        dto.setTemperature(entity.getTemperature());
        dto.setRainfall(entity.getRainfall());
        dto.setWindSpeed(entity.getWindSpeed());
        dto.setHumidity(entity.getHumidity());
        dto.setPressure(entity.getPressure());
        dto.setRecordedAt(entity.getRecordedAt());

        dto.setCreatedAt(entity.getCreatedAt());
        dto.setUpdatedAt(entity.getUpdatedAt());

        return dto;
    }

    // Entity >>>> InternalDTO
    public WeatherDataInternalDTO toInternalDTO(WeatherData entity) {

        WeatherDataInternalDTO dto = new WeatherDataInternalDTO();

        dto.setId(entity.getId());
        dto.setDisasterEventId(entity.getDisasterEvent().getId());
        dto.setLocationId(entity.getLocation().getId());

        dto.setTemperature(entity.getTemperature());
        dto.setRainfall(entity.getRainfall());
        dto.setWindSpeed(entity.getWindSpeed());
        dto.setHumidity(entity.getHumidity());
        dto.setPressure(entity.getPressure());
        dto.setRecordedAt(entity.getRecordedAt());

        return dto;
    }

    // Entity List >>>> ResponseDTO List
    public List<WeatherDataResponseDTO> toResponseDTOList(List<WeatherData> entities) {
        return entities.stream()
                .map(this::toResponseDTO)
                .collect(Collectors.toList());
    }
}