package lk.ijse.drras.repository;

import lk.ijse.drras.entity.DonationEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface DonationEventRepository extends JpaRepository<DonationEvent, UUID> {

    List<DonationEvent> findByDonation_IdOrderByCreatedAtAscIdAsc(UUID donationId);

    boolean existsByDonation_Id(UUID donationId);
}
