package lk.ijse.drras.service;

import lk.ijse.drras.dto.AcceptedCardDTO;
import lk.ijse.drras.dto.CardDonationReceipt;
import lk.ijse.drras.dto.CardDonationRequest;
import lk.ijse.drras.dto.DonationPaymentDTO;

import java.util.List;
import java.util.UUID;
import lk.ijse.drras.util.PageResponse;
import org.springframework.data.domain.Pageable;

public interface DonationPaymentService {

    DonationPaymentDTO createPayment(DonationPaymentDTO dto);

    List<AcceptedCardDTO> acceptedCards();

    CardDonationReceipt chargeCard(CardDonationRequest request);

    DonationPaymentDTO updatePayment(UUID id, DonationPaymentDTO dto);

    DonationPaymentDTO getPaymentById(UUID id);

    List<DonationPaymentDTO> getAllPayments();

    PageResponse<DonationPaymentDTO> pagePayments(Pageable pageable);

    void deletePayment(UUID id);
}