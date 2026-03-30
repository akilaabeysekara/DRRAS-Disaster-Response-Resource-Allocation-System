package lk.ijse.drras.repository.aid;

import lk.ijse.drras.entity.aid.Donation;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DonationRepository extends JpaRepository<Donation, String> {

    //Basic JPA repository
}