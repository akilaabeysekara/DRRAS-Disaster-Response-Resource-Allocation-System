package lk.ijse.drras.repository;

import lk.ijse.drras.entity.WeatherData;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WeatherDataRepository extends JpaRepository<WeatherData, String> {
}