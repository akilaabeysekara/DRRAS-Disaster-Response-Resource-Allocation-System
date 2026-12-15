package lk.ijse.drras.repository.donation;

import lk.ijse.drras.entity.donation.DonationPayment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.UUID;

@Repository
public interface DonationPaymentRepository extends JpaRepository<DonationPayment, UUID> {

    List<DonationPayment> findByDonation_Id(UUID donationId);

    boolean existsByDonation_Id(UUID donationId);

    boolean existsByTransactionReference(String transactionReference);

    boolean existsByTransactionReferenceAndIdNot(String transactionReference, UUID id);
}