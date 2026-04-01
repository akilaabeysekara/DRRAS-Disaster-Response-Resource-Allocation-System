package lk.ijse.drras.repository.disaster;

import lk.ijse.drras.entity.disaster.WeatherData;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface WeatherDataRepository extends JpaRepository<WeatherData, String> {

}