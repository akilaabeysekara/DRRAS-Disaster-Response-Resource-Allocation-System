package lk.ijse.drras.service.weather;

public interface OpenWeatherClient {

    OpenWeatherReading current(double latitude, double longitude);
}
