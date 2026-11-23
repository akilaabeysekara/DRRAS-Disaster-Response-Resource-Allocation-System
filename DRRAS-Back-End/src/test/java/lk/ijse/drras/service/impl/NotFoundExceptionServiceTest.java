package lk.ijse.drras.service.impl;

import lk.ijse.drras.dto.RescueMissionDTO;
import lk.ijse.drras.dto.RescueUpdateDTO;
import lk.ijse.drras.dto.WeatherDataDTO;
import lk.ijse.drras.exception.ResourceNotFoundException;
import lk.ijse.drras.repository.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class NotFoundExceptionServiceTest {

    @Mock private RescueTeamRepository rescueTeamRepository;
    @Mock private RescueMissionRepository rescueMissionRepository;
    @Mock private RescueUpdateRepository rescueUpdateRepository;
    @Mock private VictimRequestRepository victimRequestRepository;
    @Mock private WeatherDataRepository weatherDataRepository;
    @Mock private GeoLocationRepository geoLocationRepository;

    private final ModelMapper modelMapper = new ModelMapper();

    @Test
    void rescueTeamNotFound() {
        when(rescueTeamRepository.findById("RST9999")).thenReturn(Optional.empty());
        RescueTeamServiceImpl service = new RescueTeamServiceImpl(rescueTeamRepository, modelMapper);

        assertThatThrownBy(() -> service.getSelectedRescueTeam("RST9999"))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Rescue Team Not Found");
    }

    @Test
    void rescueMissionNotFound() {
        when(rescueMissionRepository.findById("RMS9999")).thenReturn(Optional.empty());
        RescueMissionServiceImpl service = new RescueMissionServiceImpl(
                rescueMissionRepository, rescueTeamRepository, victimRequestRepository, modelMapper);

        assertThatThrownBy(() -> service.updateRescueMission("RMS9999", new RescueMissionDTO()))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Rescue Mission Not Found");
    }

    @Test
    void rescueUpdateNotFound() {
        when(rescueUpdateRepository.findById("RUP999")).thenReturn(Optional.empty());
        RescueUpdateServiceImpl service = new RescueUpdateServiceImpl(
                rescueUpdateRepository, rescueMissionRepository, modelMapper);

        assertThatThrownBy(() -> service.updateRescueUpdate("RUP999", new RescueUpdateDTO()))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Rescue Update Not Found");
    }

    @Test
    void weatherDataNotFound() {
        when(weatherDataRepository.findById("WDT999")).thenReturn(Optional.empty());
        WeatherDataServiceImpl service = new WeatherDataServiceImpl(
                weatherDataRepository, geoLocationRepository, modelMapper);

        assertThatThrownBy(() -> service.updateWeatherData("WDT999", new WeatherDataDTO()))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Weather Data Not Found");
    }
}
