package lk.ijse.drras.repository.distribution;

import lk.ijse.drras.entity.distribution.AidDistribution;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface AidDistributionRepository extends JpaRepository<AidDistribution, UUID> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select d from AidDistribution d where d.id = :id")
    Optional<AidDistribution> findByIdForUpdate(@Param("id") UUID id);

    @Query(value = """
            select id from aid_package
            where id = :packageId
            for update
            """, nativeQuery = true)
    List<byte[]> lockPackage(@Param("packageId") UUID packageId);

    @Query(value = """
            select id from aid_distribution
            where aid_package_id = :packageId
              and victim_request_id = :requestId
              and status in ('ALLOCATED', 'DISPATCHED', 'DELIVERED')
            for update
            """, nativeQuery = true)
    List<byte[]> lockOpenForRequest(@Param("packageId") UUID packageId, @Param("requestId") UUID requestId);

    @Query(value = """
            select id from aid_distribution
            where aid_package_id = :packageId
              and status in ('ALLOCATED', 'DISPATCHED', 'DELIVERED')
            for update
            """, nativeQuery = true)
    List<byte[]> lockOpenByPackage(@Param("packageId") UUID packageId);
}