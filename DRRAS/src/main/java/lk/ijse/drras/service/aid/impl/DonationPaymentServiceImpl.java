package lk.ijse.drras.service.aid.impl;

import lombok.RequiredArgsConstructor;
import lk.ijse.drras.dto.aid.donationpayment.*;
import lk.ijse.drras.entity.aid.Donation;
import lk.ijse.drras.entity.aid.DonationPayment;
import lk.ijse.drras.mapper.aid.DonationPaymentMapper;
import lk.ijse.drras.repository.aid.DonationPaymentRepository;
import lk.ijse.drras.repository.aid.DonationRepository;
import lk.ijse.drras.service.aid.DonationPaymentService;
import lk.ijse.drras.util.IdGenerator;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DonationPaymentServiceImpl implements DonationPaymentService {

    private final DonationPaymentRepository donationPaymentRepository;
    private final DonationRepository donationRepository;
    private final DonationPaymentMapper donationPaymentMapper;
    private final IdGenerator idGenerator;

    //Create donation payment
    @Override
    public DonationPaymentResponseDTO create(DonationPaymentCreateDTO dto) {

        //Find donation
        Donation donation = donationRepository.findById(dto.getDonationId())
                .orElseThrow(() -> new RuntimeException("Donation not found"));

        //Convert DTO to entity
        DonationPayment payment = donationPaymentMapper.toEntity(dto, donation);

        //Generate ID
        payment.setId(idGenerator.generate("donation_payment", "PAY"));

        //Save entity
        DonationPayment saved = donationPaymentRepository.save(payment);

        //Return response
        return donationPaymentMapper.toResponseDTO(saved);
    }

    //Get payment by ID
    @Override
    public DonationPaymentResponseDTO getById(String id) {

        DonationPayment payment = donationPaymentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Donation payment not found"));

        return donationPaymentMapper.toResponseDTO(payment);
    }

    //Get all payments
    @Override
    public List<DonationPaymentResponseDTO> getAll() {

        List<DonationPayment> list = donationPaymentRepository.findAll();

        return donationPaymentMapper.toResponseDTOList(list);
    }

    //Update payment
    @Override
    public DonationPaymentResponseDTO update(String id, DonationPaymentUpdateDTO dto) {

        DonationPayment payment = donationPaymentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Donation payment not found"));

        //Update entity fields
        donationPaymentMapper.updateEntity(payment, dto);

        DonationPayment updated = donationPaymentRepository.save(payment);

        return donationPaymentMapper.toResponseDTO(updated);
    }

    //Delete payment
    @Override
    public void delete(String id) {

        DonationPayment payment = donationPaymentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Donation payment not found"));

        donationPaymentRepository.delete(payment);
    }
}