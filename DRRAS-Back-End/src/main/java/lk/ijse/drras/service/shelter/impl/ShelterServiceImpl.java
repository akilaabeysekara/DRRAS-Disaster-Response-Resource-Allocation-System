package lk.ijse.drras.service.shelter.impl;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lk.ijse.drras.dto.shelter.shelter.ShelterCreateDTO;
import lk.ijse.drras.dto.shelter.shelter.ShelterUpdateDTO;
import lk.ijse.drras.dto.shelter.shelter.ShelterResponseDTO;
import lk.ijse.drras.entity.shelter.Shelter;
import lk.ijse.drras.mapper.shelter.ShelterMapper;
import lk.ijse.drras.repository.shelter.ShelterRepository;
import lk.ijse.drras.service.shelter.ShelterService;
import lk.ijse.drras.util.IdGenerator;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class ShelterServiceImpl implements ShelterService {

    private final ShelterRepository shelterRepository;
    private final ShelterMapper shelterMapper;
    private final IdGenerator idGenerator;

    //Create shelter
    @Override
    public ShelterResponseDTO createShelter(ShelterCreateDTO dto) {

        //Map dto to entity
        Shelter shelter = shelterMapper.toEntity(dto);

        //Generate id
        shelter.setId(idGenerator.generate("shelter","SHL"));

        //Save shelter
        Shelter saved = shelterRepository.save(shelter);

        //Return response
        return shelterMapper.toResponse(saved);
    }

    //Update shelter
    @Override
    public ShelterResponseDTO updateShelter(ShelterUpdateDTO dto) {

        //Find existing shelter
        Shelter shelter = shelterRepository.findById(dto.getId())
                .orElseThrow(() -> new RuntimeException("Shelter not found"));

        //Update entity
        shelterMapper.updateEntity(shelter,dto);

        //Save update
        Shelter updated = shelterRepository.save(shelter);

        return shelterMapper.toResponse(updated);
    }

    //Get shelter by id
    @Override
    public ShelterResponseDTO getShelter(String id) {

        Shelter shelter = shelterRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Shelter not found"));

        return shelterMapper.toResponse(shelter);
    }

    //Get all shelters
    @Override
    public List<ShelterResponseDTO> getAllShelters() {

        List<Shelter> shelters = shelterRepository.findAll();

        return shelterMapper.toResponseList(shelters);
    }

    //Delete shelter
    @Override
    public void deleteShelter(String id) {

        Shelter shelter = shelterRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Shelter not found"));

        shelterRepository.delete(shelter);
    }
}