package lk.ijse.drras.service;

import lk.ijse.drras.dto.DonationPaymentDTO;

import java.util.List;
import java.util.UUID;
import lk.ijse.drras.util.PageResponse;
import org.springframework.data.domain.Pageable;

public interface DonationPaymentService {

    DonationPaymentDTO createPayment(DonationPaymentDTO dto);

    DonationPaymentDTO updatePayment(UUID id, DonationPaymentDTO dto);

    DonationPaymentDTO getPaymentById(UUID id);

    List<DonationPaymentDTO> getAllPayments();

    PageResponse<DonationPaymentDTO> pagePayments(Pageable pageable);

    void deletePayment(UUID id);
}