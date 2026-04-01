package lk.ijse.drras.service.shelter.impl;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lk.ijse.drras.dto.shelter.shelterresident.*;
import lk.ijse.drras.entity.person.Recipient;
import lk.ijse.drras.entity.shelter.Shelter;
import lk.ijse.drras.entity.shelter.ShelterResident;
import lk.ijse.drras.mapper.shelter.ShelterResidentMapper;
import lk.ijse.drras.repository.person.RecipientRepository;
import lk.ijse.drras.repository.shelter.ShelterRepository;
import lk.ijse.drras.repository.shelter.ShelterResidentRepository;
import lk.ijse.drras.service.shelter.ShelterResidentService;
import lk.ijse.drras.util.IdGenerator;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class ShelterResidentServiceImpl implements ShelterResidentService {

    private final ShelterResidentRepository repository;
    private final ShelterRepository shelterRepository;
    private final RecipientRepository recipientRepository;

    private final ShelterResidentMapper mapper;
    private final IdGenerator idGenerator;

    //Create shelter resident
    @Override
    public ShelterResidentResponseDTO createShelterResident(ShelterResidentCreateDTO dto) {

        //Validate shelter
        Shelter shelter = shelterRepository.findById(dto.getShelterId())
                .orElseThrow(() -> new RuntimeException("Shelter not found"));

        //Validate recipient
        Recipient recipient = recipientRepository.findById(dto.getRecipientId())
                .orElseThrow(() -> new RuntimeException("Recipient not found"));

        //Convert DTO to entity
        ShelterResident resident = mapper.toEntity(dto, shelter, recipient);

        //Generate ID
        resident.setId(idGenerator.generate("shelter_resident", "SRE"));

        //Save entity
        repository.save(resident);

        return mapper.toResponseDTO(resident);
    }

    //Update resident checkout
    @Override
    public ShelterResidentResponseDTO updateShelterResident(ShelterResidentUpdateDTO dto) {

        //Find resident
        ShelterResident resident = repository.findById(dto.getId())
                .orElseThrow(() -> new RuntimeException("Shelter resident not found"));

        //Update entity
        mapper.updateEntity(resident, dto);

        return mapper.toResponseDTO(resident);
    }

    //Get resident by ID
    @Override
    public ShelterResidentResponseDTO getShelterResidentById(String id) {

        ShelterResident resident = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Shelter resident not found"));

        return mapper.toResponseDTO(resident);
    }

    //Get all residents
    @Override
    public List<ShelterResidentResponseDTO> getAllShelterResidents() {

        List<ShelterResident> residents = repository.findAll();

        return mapper.toResponseDTOList(residents);
    }

    //Delete resident
    @Override
    public void deleteShelterResident(String id) {

        ShelterResident resident = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Shelter resident not found"));

        repository.delete(resident);
    }
}