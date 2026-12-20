package lk.ijse.drras.service.donation;

import lk.ijse.drras.dto.donation.AcceptedCardDTO;
import lk.ijse.drras.dto.donation.CardPaymentStatus;
import lk.ijse.drras.dto.donation.DonationPaymentDTO;
import lk.ijse.drras.dto.donation.PayHereCheckoutRequest;
import lk.ijse.drras.dto.donation.PayHereCheckoutResponse;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import lk.ijse.drras.util.PageResponse;
import org.springframework.data.domain.Pageable;

public interface DonationPaymentService {

    DonationPaymentDTO createPayment(DonationPaymentDTO dto);

    List<AcceptedCardDTO> acceptedCards();

    PayHereCheckoutResponse startCardCheckout(PayHereCheckoutRequest request);

    void applyPayHereNotification(Map<String, String> form);

    CardPaymentStatus cardPaymentStatus(String orderId);

    DonationPaymentDTO updatePayment(UUID id, DonationPaymentDTO dto);

    DonationPaymentDTO getPaymentById(UUID id);

    List<DonationPaymentDTO> getAllPayments();

    PageResponse<DonationPaymentDTO> pagePayments(Pageable pageable);

    void deletePayment(UUID id);
}
