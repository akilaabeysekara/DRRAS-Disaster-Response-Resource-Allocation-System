package lk.ijse.drras.repository.geo;

import lk.ijse.drras.entity.geo.GeoLocationEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface GeoLocationEventRepository extends JpaRepository<GeoLocationEvent, UUID> {

    List<GeoLocationEvent> findByGeoLocation_IdOrderByCreatedAtAscIdAsc(UUID geoLocationId);

    boolean existsByGeoLocation_Id(UUID geoLocationId);
}
