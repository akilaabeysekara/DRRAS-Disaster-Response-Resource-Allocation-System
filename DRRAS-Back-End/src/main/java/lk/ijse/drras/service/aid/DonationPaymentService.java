package lk.ijse.drras.service.aid;

import lk.ijse.drras.dto.aid.donationpayment.*;

import java.util.List;

public interface DonationPaymentService {

    //Create new payment
    DonationPaymentResponseDTO create(DonationPaymentCreateDTO dto);

    //Get payment by id
    DonationPaymentResponseDTO getById(String id);

    //Get all payments
    List<DonationPaymentResponseDTO> getAll();

    //Update payment
    DonationPaymentResponseDTO update(String id, DonationPaymentUpdateDTO dto);

    //Delete payment
    void delete(String id);

}