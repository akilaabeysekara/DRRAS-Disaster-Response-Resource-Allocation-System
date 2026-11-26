package lk.ijse.drras.repository;

import lk.ijse.drras.entity.DonationItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.UUID;

@Repository
public interface DonationItemRepository extends JpaRepository<DonationItem, UUID> {

    List<DonationItem> findByDonation_Id(UUID donationId);

    boolean existsByDonation_Id(UUID donationId);
}