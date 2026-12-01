package lk.ijse.drras.repository;

import lk.ijse.drras.entity.WeatherData;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface WeatherDataRepository extends JpaRepository<WeatherData, UUID> {

    long countByLocation_Id(UUID locationId);

    @Query("""
            select w from WeatherData w
            join w.location location
            where (:district is null or location.district = :district)
              and (:province is null or location.province = :province)
              and (:minLat is null or (
                    location.latitude >= :minLat and location.latitude <= :maxLat
                    and location.longitude >= :minLng and location.longitude <= :maxLng))
            order by w.recordedAt desc, w.id asc
            """)
    List<WeatherData> findLocatedCandidates(
            @Param("district") String district,
            @Param("province") String province,
            @Param("minLat") Double minLat,
            @Param("maxLat") Double maxLat,
            @Param("minLng") Double minLng,
            @Param("maxLng") Double maxLng
    );
}