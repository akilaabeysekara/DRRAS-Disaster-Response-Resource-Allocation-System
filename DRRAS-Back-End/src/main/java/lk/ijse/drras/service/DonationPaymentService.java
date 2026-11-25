package lk.ijse.drras.service;

import lk.ijse.drras.dto.DonationPaymentDTO;

import java.util.List;
import java.util.UUID;

public interface DonationPaymentService {

    DonationPaymentDTO createPayment(DonationPaymentDTO dto);

    DonationPaymentDTO updatePayment(UUID id, DonationPaymentDTO dto);

    DonationPaymentDTO getPaymentById(UUID id);

    List<DonationPaymentDTO> getAllPayments();

    void deletePayment(UUID id);
}