package lk.ijse.drras.repository.location;

import lk.ijse.drras.entity.location.GeoLocation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface GeoLocationRepository extends JpaRepository<GeoLocation, String> {

    List<GeoLocation> findByDistrict(String district);

}