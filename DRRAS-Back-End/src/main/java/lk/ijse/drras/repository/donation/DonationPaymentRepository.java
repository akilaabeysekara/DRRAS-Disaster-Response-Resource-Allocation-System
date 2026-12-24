package lk.ijse.drras.repository.donation;

import lk.ijse.drras.entity.donation.DonationPayment;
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
public interface DonationPaymentRepository extends JpaRepository<DonationPayment, UUID> {

    List<DonationPayment> findByDonation_Id(UUID donationId);

    boolean existsByDonation_Id(UUID donationId);

    boolean existsByTransactionReference(String transactionReference);

    boolean existsByTransactionReferenceAndIdNot(String transactionReference, UUID id);

    Optional<DonationPayment> findByTransactionReference(String transactionReference);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select payment from DonationPayment payment where payment.transactionReference = :reference")
    Optional<DonationPayment> findByTransactionReferenceForUpdate(@Param("reference") String reference);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select payment from DonationPayment payment where payment.id = :id")
    Optional<DonationPayment> findByIdForUpdate(@Param("id") UUID id);

    @Query("select payment from DonationPayment payment join fetch payment.donation donation join fetch donation.donor where payment.id = :id")
    Optional<DonationPayment> findByIdWithDonationAndDonor(@Param("id") UUID id);

    boolean existsByGatewayPaymentIdAndIdNot(String gatewayPaymentId, UUID id);

    @Query("""
            select payment.id from DonationPayment payment
            join payment.donation donation
            where payment.receiptEmailStatus = lk.ijse.drras.enums.donation.ReceiptEmailStatus.FAILED
              and donation.status = lk.ijse.drras.enums.donation.DonationStatus.VERIFIED
              and donation.type = lk.ijse.drras.enums.donation.DonationType.MONEY
              and payment.status in (
                    lk.ijse.drras.enums.donation.PaymentStatus.SUCCESS,
                    lk.ijse.drras.enums.donation.PaymentStatus.RECORDED)
            """)
    List<UUID> findFailedConfirmedReceiptIds();
}
