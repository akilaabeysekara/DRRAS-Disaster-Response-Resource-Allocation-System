package lk.ijse.drras.service;

import lk.ijse.drras.dto.DonationPaymentDTO;

import java.util.List;

public interface DonationPaymentService {

    DonationPaymentDTO createPayment(DonationPaymentDTO dto);

    DonationPaymentDTO updatePayment(String id, DonationPaymentDTO dto);

    DonationPaymentDTO getPaymentById(String id);

    List<DonationPaymentDTO> getAllPayments();

    void deletePayment(String id);
}