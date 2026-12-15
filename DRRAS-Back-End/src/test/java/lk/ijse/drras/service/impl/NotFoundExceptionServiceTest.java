package lk.ijse.drras.service.impl;
import lk.ijse.drras.service.rescue.impl.RescueMissionServiceImpl;
import lk.ijse.drras.service.rescue.impl.RescueTeamServiceImpl;
import lk.ijse.drras.service.rescue.impl.RescueUpdateServiceImpl;
import lk.ijse.drras.service.weather.impl.WeatherDataServiceImpl;


import lk.ijse.drras.dto.rescue.RescueMissionDTO;
import lk.ijse.drras.dto.rescue.RescueUpdateDTO;
import lk.ijse.drras.dto.WeatherDataDTO;
import lk.ijse.drras.exception.ResourceNotFoundException;
import lk.ijse.drras.repository.geo.GeoLocationRepository;
import lk.ijse.drras.repository.rescue.RescueMissionRepository;
import lk.ijse.drras.repository.rescue.RescueTeamRepository;
import lk.ijse.drras.repository.rescue.RescueUpdateRepository;
import lk.ijse.drras.repository.inventory.ResourceReservationRepository;
import lk.ijse.drras.repository.victim.VictimRequestRepository;
import lk.ijse.drras.repository.WeatherDataRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;

import java.util.Optional;
import java.util.UUID;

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

    @Mock private ResourceReservationRepository resourceReservationRepository;

    private final ModelMapper modelMapper = new ModelMapper();
    private final UUID missingId = UUID.fromString("123e4567-e89b-42d3-a456-426614174000");

    @Test
    void rescueTeamNotFound() {
        when(rescueTeamRepository.findById(missingId)).thenReturn(Optional.empty());
        RescueTeamServiceImpl service = new RescueTeamServiceImpl(
                rescueTeamRepository, rescueMissionRepository, victimRequestRepository, modelMapper);

        assertThatThrownBy(() -> service.getSelectedRescueTeam(missingId))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Rescue Team Not Found");
    }

    @Test
    void rescueMissionNotFound() {
        when(rescueMissionRepository.findTeamIdById(missingId)).thenReturn(Optional.empty());
        RescueMissionServiceImpl service = new RescueMissionServiceImpl(
                rescueMissionRepository,
                rescueTeamRepository,
                victimRequestRepository,
                resourceReservationRepository,
                rescueUpdateRepository,
                modelMapper,
                null,
                null);

        assertThatThrownBy(() -> service.updateRescueMission(missingId, new RescueMissionDTO()))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Rescue Mission Not Found");
    }

    @Test
    void rescueUpdateNotFound() {
        when(rescueUpdateRepository.findById(missingId)).thenReturn(Optional.empty());
        RescueUpdateServiceImpl service = new RescueUpdateServiceImpl(
                rescueUpdateRepository, rescueMissionRepository, modelMapper);

        assertThatThrownBy(() -> service.updateRescueUpdate(missingId, new RescueUpdateDTO()))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Rescue Update Not Found");
    }

    @Test
    void weatherDataNotFound() {
        when(weatherDataRepository.findById(missingId)).thenReturn(Optional.empty());
        WeatherDataServiceImpl service = new WeatherDataServiceImpl(
                weatherDataRepository, geoLocationRepository, modelMapper, null);

        assertThatThrownBy(() -> service.updateWeatherData(missingId, new WeatherDataDTO()))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Weather Data Not Found");
    }
}
