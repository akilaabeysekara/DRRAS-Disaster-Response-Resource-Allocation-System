package lk.ijse.drras.service.impl;
import lk.ijse.drras.service.weather.impl.WeatherDataServiceImpl;


import lk.ijse.drras.dto.CityWeatherDTO;
import lk.ijse.drras.entity.geo.GeoLocation;
import lk.ijse.drras.entity.WeatherData;
import lk.ijse.drras.exception.CustomException;
import lk.ijse.drras.repository.geo.GeoLocationRepository;
import lk.ijse.drras.repository.WeatherDataRepository;
import lk.ijse.drras.service.weather.OpenWeatherClient;
import lk.ijse.drras.service.weather.SriLankaCities;
import lk.ijse.drras.service.weather.OpenWeatherReading;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class WeatherDataServiceImplTest {

    @Mock private WeatherDataRepository weatherDataRepository;
    @Mock private GeoLocationRepository geoLocationRepository;
    @Mock private OpenWeatherClient openWeatherClient;

    private final ModelMapper modelMapper = new ModelMapper();

    @Test
    void recentNearbyObservationIsReturnedWithoutCallingOpenWeather() {
        WeatherDataServiceImpl service = service();
        WeatherData stored = observation(6.9271, 79.8612, java.time.LocalDateTime.now(java.time.ZoneId.of("Asia/Colombo")).minusMinutes(5));
        when(weatherDataRepository.findLocatedCandidates(isNull(), isNull(), anyDouble(), anyDouble(), anyDouble(), anyDouble()))
                .thenReturn(List.of(stored));

        assertThat(service.recordCurrentObservation(6.93, 79.86).getId()).isEqualTo(stored.getId().toString());

        verify(openWeatherClient, never()).current(anyDouble(), anyDouble());
        verify(weatherDataRepository, never()).save(any());
    }

    @Test
    void openWeatherReadingIsStoredOnANewLocation() {
        WeatherDataServiceImpl service = service();
        when(weatherDataRepository.findLocatedCandidates(isNull(), isNull(), anyDouble(), anyDouble(), anyDouble(), anyDouble()))
                .thenReturn(List.of());
        when(openWeatherClient.current(6.9271, 79.8612)).thenReturn(reading());
        when(geoLocationRepository.save(any(GeoLocation.class))).thenAnswer(invocation -> {
            GeoLocation location = invocation.getArgument(0);
            location.setId(UUID.randomUUID());
            return location;
        });
        when(weatherDataRepository.save(any(WeatherData.class))).thenAnswer(invocation -> {
            WeatherData weather = invocation.getArgument(0);
            weather.setId(UUID.randomUUID());
            return weather;
        });

        var dto = service.recordCurrentObservation(6.9271, 79.8612);

        assertThat(dto.getTemperature()).isEqualTo(28.4);
        assertThat(dto.getRainfall()).isEqualTo(38.6);
        assertThat(dto.getWindSpeed()).isEqualTo(54.0);
        assertThat(dto.getHumidity()).isEqualTo(88.0);
        assertThat(dto.getDistrict()).isEqualTo("Colombo");
        assertThat(dto.getProvince()).isEqualTo("Western");
        assertThat(dto.getAddress()).isEqualTo("Colombo");
        assertThat(dto.getLocationId()).isNotBlank();
    }

    @Test
    void staleNearbyReadingUsesTheSameLocation() {
        WeatherDataServiceImpl service = service();
        WeatherData stored = observation(6.9271, 79.8612, java.time.LocalDateTime.now(java.time.ZoneId.of("Asia/Colombo")).minusHours(3));
        when(weatherDataRepository.findLocatedCandidates(isNull(), isNull(), anyDouble(), anyDouble(), anyDouble(), anyDouble()))
                .thenReturn(List.of(stored));
        when(openWeatherClient.current(6.9271, 79.8612)).thenReturn(reading());
        when(weatherDataRepository.save(any(WeatherData.class))).thenAnswer(invocation -> {
            WeatherData weather = invocation.getArgument(0);
            weather.setId(UUID.randomUUID());
            return weather;
        });

        var dto = service.recordCurrentObservation(6.9271, 79.8612);

        assertThat(dto.getLocationId()).isEqualTo(stored.getLocation().getId().toString());
        assertThat(dto.getTemperature()).isEqualTo(28.4);
        verify(geoLocationRepository, never()).save(any());
    }

    @Test
    void majorCityObservationsStayInProvinceOrderAndReuseTheSnapshot() {
        WeatherDataServiceImpl service = service();
        when(openWeatherClient.current(anyDouble(), anyDouble())).thenReturn(reading());

        List<CityWeatherDTO> first = service.majorCityObservations();
        List<CityWeatherDTO> second = service.majorCityObservations();

        assertThat(first).hasSize(SriLankaCities.majorCities().size());
        assertThat(first.get(0).getCity()).isEqualTo("Kandy");
        assertThat(first.get(0).getDistrict()).isEqualTo("Kandy");
        assertThat(first.get(0).getProvince()).isEqualTo("Central");
        assertThat(first.get(first.size() - 1).getCity()).isEqualTo("Kalutara");
        assertThat(first.get(first.size() - 1).getProvince()).isEqualTo("Western");
        assertThat(first).extracting(CityWeatherDTO::getDistrict).contains(
                "Colombo", "Gampaha", "Jaffna", "Kandy", "Galle", "Anuradhapura");
        assertThat(second).isSameAs(first);
        verify(openWeatherClient, times(SriLankaCities.majorCities().size())).current(anyDouble(), anyDouble());
    }

    @Test
    void aFailedCityIsLeftOutOfTheLiveList() {
        WeatherDataServiceImpl service = service();
        when(openWeatherClient.current(anyDouble(), anyDouble())).thenAnswer(invocation -> {
            double latitude = invocation.getArgument(0);
            if (Math.abs(latitude - 6.9271) < 0.0001) {
                throw new CustomException("OpenWeather did not return weather for this location.");
            }
            return reading();
        });

        List<CityWeatherDTO> cities = service.majorCityObservations();

        assertThat(cities).extracting(CityWeatherDTO::getCity).doesNotContain("Colombo");
        assertThat(cities).extracting(CityWeatherDTO::getCity).contains("Kandy", "Galle", "Jaffna");
    }

    @Test
    void openWeatherFailureForEveryCityIsReported() {
        WeatherDataServiceImpl service = service();
        when(openWeatherClient.current(anyDouble(), anyDouble()))
                .thenThrow(new CustomException("OpenWeather is not configured. Set OPENWEATHER_API_KEY."));

        assertThatThrownBy(service::majorCityObservations)
                .isInstanceOf(CustomException.class)
                .hasMessage("OpenWeather is not configured. Set OPENWEATHER_API_KEY.");
    }

    @Test
    void coordinatesOutsideTheValidRangeAreRejected() {
        WeatherDataServiceImpl service = service();

        assertThatThrownBy(() -> service.recordCurrentObservation(120, 79.86))
                .isInstanceOf(CustomException.class);

        verify(openWeatherClient, never()).current(anyDouble(), anyDouble());
    }

    private WeatherDataServiceImpl service() {
        return new WeatherDataServiceImpl(weatherDataRepository, geoLocationRepository, modelMapper, openWeatherClient);
    }

    private static OpenWeatherReading reading() {
        return new OpenWeatherReading(28.4, 38.6, 54.0, 88.0, LocalDateTime.of(2026, 11, 28, 13, 0), "Colombo", "LK");
    }

    private static WeatherData observation(double latitude, double longitude, LocalDateTime recordedAt) {
        GeoLocation location = new GeoLocation();
        location.setId(UUID.randomUUID());
        location.setLatitude(latitude);
        location.setLongitude(longitude);
        location.setAddress("Colombo");
        location.setDistrict("Colombo");
        location.setProvince("Western");
        WeatherData weather = new WeatherData();
        weather.setId(UUID.randomUUID());
        weather.setTemperature(27.0);
        weather.setRainfall(1.0);
        weather.setWindSpeed(10.0);
        weather.setHumidity(70.0);
        weather.setRecordedAt(recordedAt);
        weather.setLocation(location);
        return weather;
    }
}
