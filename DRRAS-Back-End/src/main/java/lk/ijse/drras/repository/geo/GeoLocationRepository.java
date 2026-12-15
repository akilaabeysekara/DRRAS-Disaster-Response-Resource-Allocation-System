package lk.ijse.drras.repository.geo;

import lk.ijse.drras.entity.geo.GeoLocation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface GeoLocationRepository extends JpaRepository<GeoLocation, UUID> {

    @Query("""
            select g from GeoLocation g
            where (:district is null or g.district = :district)
              and (:province is null or g.province = :province)
              and (:minLat is null or (
                    g.latitude >= :minLat and g.latitude <= :maxLat
                    and g.longitude >= :minLng and g.longitude <= :maxLng))
            order by g.district asc, g.province asc, g.id asc
            """)
    List<GeoLocation> findMapCandidates(
            @Param("district") String district,
            @Param("province") String province,
            @Param("minLat") Double minLat,
            @Param("maxLat") Double maxLat,
            @Param("minLng") Double minLng,
            @Param("maxLng") Double maxLng
    );
}