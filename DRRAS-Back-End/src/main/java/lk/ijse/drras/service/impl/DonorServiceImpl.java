package lk.ijse.drras.service.impl;

import lk.ijse.drras.dto.DonorDTO;
import lk.ijse.drras.entity.Donor;
import lk.ijse.drras.exception.CustomException;
import lk.ijse.drras.repository.DonorRepository;
import lk.ijse.drras.service.DonorService;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;
import java.util.UUID;
import lk.ijse.drras.util.PageResponse;
import org.springframework.data.domain.Pageable;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class DonorServiceImpl implements DonorService {

    private final DonorRepository donorRepository;
    private final ModelMapper modelMapper;

    //Create donor
    @Override
    public DonorDTO createDonor(DonorDTO dto) {

        if (donorRepository.existsByEmail(dto.getEmail())) {
            throw new CustomException("Email already exists");
        }

        Donor donor = modelMapper.map(dto, Donor.class);


        Donor savedDonor = donorRepository.save(donor);

        return modelMapper.map(savedDonor, DonorDTO.class);
    }

    //Update donor
    @Override
    public DonorDTO updateDonor(UUID id, DonorDTO dto) {

        Donor donor = donorRepository.findById(id)
                .orElseThrow(() -> new CustomException("Donor not found"));

        if (dto.getName() != null) {
            donor.setName(dto.getName());
        }

        if (dto.getEmail() != null && !dto.getEmail().equals(donor.getEmail())) {

            if (donorRepository.existsByEmail(dto.getEmail())) {
                throw new CustomException("Email already exists");
            }

            donor.setEmail(dto.getEmail());
        }

        if (dto.getPhone() != null) {
            donor.setPhone(dto.getPhone());
        }

        Donor updatedDonor = donorRepository.save(donor);

        return modelMapper.map(updatedDonor, DonorDTO.class);
    }

    //Get donor by ID
    @Override
    public DonorDTO getDonorById(UUID id) {

        Donor donor = donorRepository.findById(id)
                .orElseThrow(() -> new CustomException("Donor not found"));

        return modelMapper.map(donor, DonorDTO.class);
    }

    //Get all donors
    @Override
    public List<DonorDTO> getAllDonors() {

        return donorRepository.findAll()
                .stream()
                .map(donor -> modelMapper.map(donor, DonorDTO.class))
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<DonorDTO> pageDonors(Pageable pageable) {
        return PageResponse.of(donorRepository.findAll(pageable), donor -> modelMapper.map(donor, DonorDTO.class));
    }

    //Delete donor
    @Override
    public void deleteDonor(UUID id) {

        Donor donor = donorRepository.findById(id)
                .orElseThrow(() -> new CustomException("Donor not found"));

        donorRepository.delete(donor);
    }
}