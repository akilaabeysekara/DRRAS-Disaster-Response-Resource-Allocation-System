package lk.ijse.drras.repository.donation;

import lk.ijse.drras.entity.donation.Donation;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface DonationRepository extends JpaRepository<Donation, UUID> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select d from Donation d where d.id = :id")
    Optional<Donation> findByIdForUpdate(@Param("id") UUID id);

    @Query("select donation from Donation donation join fetch donation.donor donor left join fetch donor.user where donation.id = :id")
    Optional<Donation> findByIdWithDonor(@Param("id") UUID id);
}
