package lk.ijse.drras.repository;

import lk.ijse.drras.entity.WeatherData;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface WeatherDataRepository extends JpaRepository<WeatherData, UUID> {

    long countByLocation_Id(UUID locationId);
}