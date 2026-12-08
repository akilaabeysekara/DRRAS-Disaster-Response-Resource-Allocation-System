package lk.ijse.drras.service.impl;

import lk.ijse.drras.dto.WeatherDataDTO;
import lk.ijse.drras.entity.GeoLocation;
import lk.ijse.drras.entity.WeatherData;
import lk.ijse.drras.exception.ResourceNotFoundException;
import lk.ijse.drras.repository.GeoLocationRepository;
import lk.ijse.drras.repository.WeatherDataRepository;
import lk.ijse.drras.service.WeatherDataService;
import lk.ijse.drras.service.weather.OpenWeatherClient;
import lk.ijse.drras.service.weather.OpenWeatherReading;
import lk.ijse.drras.service.weather.SriLankaPlaces;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.UUID;
import lk.ijse.drras.util.PageResponse;
import org.springframework.data.domain.Pageable;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class WeatherDataServiceImpl implements WeatherDataService {

    private static final ZoneId COLOMBO = ZoneId.of("Asia/Colombo");
    private static final double REUSE_RADIUS_KM = 8;
    private static final double SEARCH_DEGREES = 0.12;
    private static final int FRESH_MINUTES = 30;

    private final WeatherDataRepository weatherDataRepository;
    private final GeoLocationRepository geoLocationRepository;
    private final ModelMapper modelMapper;
    private final OpenWeatherClient openWeatherClient;

    @Override
    public void saveWeatherData(WeatherDataDTO dto) {

        WeatherData weatherData = modelMapper.map(dto, WeatherData.class);


        GeoLocation geoLocation = geoLocationRepository.findById(UUID.fromString(dto.getLocationId()))
                .orElseThrow(() -> new ResourceNotFoundException("Location Not Found"));

        weatherData.setLocation(geoLocation);

        weatherDataRepository.save(weatherData);
    }

    @Override
    public void updateWeatherData(UUID id, WeatherDataDTO dto) {

        WeatherData weatherData = weatherDataRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Weather Data Not Found"));

        weatherData.setTemperature(dto.getTemperature());
        weatherData.setRainfall(dto.getRainfall());
        weatherData.setWindSpeed(dto.getWindSpeed());
        weatherData.setHumidity(dto.getHumidity());
        weatherData.setRecordedAt(dto.getRecordedAt());

        GeoLocation geoLocation = geoLocationRepository.findById(UUID.fromString(dto.getLocationId()))
                .orElseThrow(() -> new ResourceNotFoundException("Location Not Found"));

        weatherData.setLocation(geoLocation);

        weatherDataRepository.save(weatherData);
    }

    @Override
    public void deleteWeatherData(UUID id) {

        weatherDataRepository.deleteById(id);
    }

    @Override
    public WeatherDataDTO getSelectedWeatherData(UUID id) {

        WeatherData weatherData = weatherDataRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Weather Data Not Found"));

        return toDto(weatherData);
    }

    @Override
    public List<WeatherDataDTO> getAllWeatherData() {

        return weatherDataRepository.findAll()
                .stream()
                .map(this::toDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<WeatherDataDTO> pageWeatherData(Pageable pageable) {
        return PageResponse.of(weatherDataRepository.findAll(pageable), this::toDto);
    }

    @Override
    @Transactional
    public WeatherDataDTO recordCurrentObservation(double latitude, double longitude) {
        GeoLocationServiceImpl.requireCoordinate(latitude, longitude);

        WeatherData nearby = closestObservation(latitude, longitude);
        if (nearby != null && fresh(nearby)) {
            return toDto(nearby);
        }

        OpenWeatherReading reading = openWeatherClient.current(latitude, longitude);
        GeoLocation location = nearby == null ? null : nearby.getLocation();
        if (location == null) {
            location = geoLocationRepository.save(locationFor(latitude, longitude, reading));
        }

        WeatherData weatherData = new WeatherData();
        weatherData.setTemperature(reading.temperature());
        weatherData.setRainfall(reading.rainfall());
        weatherData.setWindSpeed(reading.windSpeed());
        weatherData.setHumidity(reading.humidity());
        weatherData.setRecordedAt(reading.recordedAt());
        weatherData.setLocation(location);
        return toDto(weatherDataRepository.save(weatherData));
    }

    private WeatherData closestObservation(double latitude, double longitude) {
        List<WeatherData> rows = weatherDataRepository.findLocatedCandidates(
                null,
                null,
                latitude - SEARCH_DEGREES,
                latitude + SEARCH_DEGREES,
                longitude - SEARCH_DEGREES,
                longitude + SEARCH_DEGREES);
        WeatherData closest = null;
        double closestKm = REUSE_RADIUS_KM;
        for (WeatherData row : rows) {
            GeoLocation location = row.getLocation();
            if (location == null || location.getLatitude() == null || location.getLongitude() == null) {
                continue;
            }
            double km = SriLankaPlaces.distanceKm(
                    latitude, longitude, location.getLatitude(), location.getLongitude());
            if (km > REUSE_RADIUS_KM) {
                continue;
            }
            if (closest == null || km < closestKm) {
                closest = row;
                closestKm = km;
            }
        }
        return closest;
    }

    private static boolean fresh(WeatherData weatherData) {
        LocalDateTime recordedAt = weatherData.getRecordedAt();
        return recordedAt != null
                && !recordedAt.isBefore(LocalDateTime.now(COLOMBO).minusMinutes(FRESH_MINUTES));
    }

    private static GeoLocation locationFor(double latitude, double longitude, OpenWeatherReading reading) {
        SriLankaPlaces.Place place = SriLankaPlaces.nearest(latitude, longitude);
        String placeName = clip(reading.placeName(), 120, "Current location");
        String district = place == null ? clip(placeName, 100, "Unspecified") : place.district();
        String province = place == null ? clip(reading.country(), 100, "Unspecified") : place.province();
        String address = place != null && !placeName.equalsIgnoreCase(district)
                ? clip(placeName + ", " + district, 255, district)
                : clip(placeName, 255, "Current location");

        GeoLocation location = new GeoLocation();
        location.setLatitude(round4(latitude));
        location.setLongitude(round4(longitude));
        location.setAddress(address);
        location.setDistrict(district);
        location.setProvince(province);
        return location;
    }

    private WeatherDataDTO toDto(WeatherData weatherData) {
        WeatherDataDTO dto = modelMapper.map(weatherData, WeatherDataDTO.class);
        GeoLocation location = weatherData.getLocation();
        if (location != null && location.getId() != null) {
            dto.setLocationId(location.getId().toString());
            dto.setAddress(location.getAddress());
            dto.setDistrict(location.getDistrict());
            dto.setProvince(location.getProvince());
        }
        return dto;
    }

    private static double round4(double value) {
        return Math.round(value * 10_000d) / 10_000d;
    }

    private static String clip(String value, int max, String fallback) {
        if (value == null) {
            return fallback;
        }
        String trimmed = value.trim().replaceAll("\\s+", " ");
        if (trimmed.isEmpty()) {
            return fallback;
        }
        return trimmed.length() <= max ? trimmed : trimmed.substring(0, max);
    }
}