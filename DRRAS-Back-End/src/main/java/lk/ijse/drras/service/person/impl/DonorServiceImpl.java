package lk.ijse.drras.service.person.impl;

import lk.ijse.drras.dto.person.donor.*;
import lk.ijse.drras.entity.person.Donor;
import lk.ijse.drras.mapper.person.DonorMapper;
import lk.ijse.drras.repository.person.DonorRepository;
import lk.ijse.drras.service.person.DonorService;
import lk.ijse.drras.util.IdGenerator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DonorServiceImpl implements DonorService {

    private final DonorRepository donorRepository;
    private final DonorMapper donorMapper;
    private final IdGenerator idGenerator;


    //Create donor
    @Override
    public DonorResponseDTO createDonor(DonorCreateDTO dto) {

        //Check email duplicate
        if (donorRepository.existsByEmail(dto.getEmail())) {
            throw new RuntimeException("Email already registered");
        }

        //Convert DTO to entity
        Donor donor = donorMapper.toEntity(dto);

        //Generate ID
        donor.setId(idGenerator.generate("donor", "DON"));

        //Save donor
        donorRepository.save(donor);

        //Return response
        return donorMapper.toResponse(donor);
    }



    //Update donor
    @Override
    public DonorResponseDTO updateDonor(String id, DonorUpdateDTO dto) {

        //Find donor
        Donor donor = donorRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Donor not found"));

        //Update entity
        donorMapper.updateEntity(donor, dto);

        //Save update
        donorRepository.save(donor);

        return donorMapper.toResponse(donor);
    }



    //Get donor by ID
    @Override
    public DonorResponseDTO getDonor(String id) {

        Donor donor = donorRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Donor not found"));

        return donorMapper.toResponse(donor);
    }



    //Get all donors
    @Override
    public List<DonorResponseDTO> getAllDonors() {

        List<Donor> donors = donorRepository.findAll();

        return donorMapper.toResponseList(donors);
    }



    //Delete donor
    @Override
    public void deleteDonor(String id) {

        Donor donor = donorRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Donor not found"));

        donorRepository.delete(donor);
    }
}