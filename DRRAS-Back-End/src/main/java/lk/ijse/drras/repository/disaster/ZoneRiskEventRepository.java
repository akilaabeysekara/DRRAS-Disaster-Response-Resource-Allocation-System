package lk.ijse.drras.repository.disaster;

import lk.ijse.drras.entity.disaster.ZoneRiskEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ZoneRiskEventRepository extends JpaRepository<ZoneRiskEvent, UUID> {

    Optional<ZoneRiskEvent> findFirstByDisasterZone_IdOrderByCreatedAtDescIdDesc(UUID disasterZoneId);

    List<ZoneRiskEvent> findByDisasterZone_IdIn(Collection<UUID> zoneIds);

    List<ZoneRiskEvent> findByDisasterZone_IdOrderByCreatedAtAscIdAsc(UUID disasterZoneId);

    boolean existsByDisasterZone_Id(UUID disasterZoneId);
}
