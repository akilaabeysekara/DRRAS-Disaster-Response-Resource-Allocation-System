package lk.ijse.drras.repository.aid;

import lk.ijse.drras.entity.aid.DonationPayment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DonationPaymentRepository extends JpaRepository<DonationPayment, String> {

}