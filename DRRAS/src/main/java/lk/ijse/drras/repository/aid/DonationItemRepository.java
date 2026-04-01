package lk.ijse.drras.repository.aid;

import lk.ijse.drras.entity.aid.DonationItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DonationItemRepository extends JpaRepository<DonationItem, String> {

    //Find donation items by donation
    List<DonationItem> findByDonation_Id(String donationId);

}