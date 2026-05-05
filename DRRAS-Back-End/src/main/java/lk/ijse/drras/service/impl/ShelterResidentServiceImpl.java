package lk.ijse.drras.service.impl;

import lk.ijse.drras.dto.ShelterResidentDTO;
import lk.ijse.drras.entity.Shelter;
import lk.ijse.drras.entity.ShelterResident;
import lk.ijse.drras.exception.CustomException;
import lk.ijse.drras.repository.ShelterRepository;
import lk.ijse.drras.repository.ShelterResidentRepository;
import lk.ijse.drras.service.ShelterResidentService;
import lk.ijse.drras.util.IdGenerator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ShelterResidentServiceImpl implements ShelterResidentService {

    private final ShelterResidentRepository shelterResidentRepository;
    private final ShelterRepository shelterRepository;
    private final IdGenerator idGenerator;

    //Create resident
    @Override
    public ShelterResidentDTO createShelterResident(ShelterResidentDTO dto) {

        Shelter shelter = shelterRepository.findById(dto.getShelterId())
                .orElseThrow(() -> new CustomException("Shelter not found"));

        //🔥 Important rule: capacity check
        if (shelter.getCurrentOccupancy() >= shelter.getCapacity()) {
            throw new CustomException("Shelter is full");
        }

        ShelterResident resident = new ShelterResident();

        resident.setId(idGenerator.generate("shelter_resident", "SHR"));
        resident.setName(dto.getName());
        resident.setCheckInTime(dto.getCheckInTime());
        resident.setShelter(shelter);

        //🔥 Update occupancy
        shelter.setCurrentOccupancy(shelter.getCurrentOccupancy() + 1);

        ShelterResident saved = shelterResidentRepository.save(resident);

        return convertToDTO(saved);
    }

    //Get by ID
    @Override
    public ShelterResidentDTO getShelterResidentById(String id) {

        ShelterResident resident = shelterResidentRepository.findById(id)
                .orElseThrow(() -> new CustomException("Resident not found"));

        return convertToDTO(resident);
    }

    //Get all
    @Override
    public List<ShelterResidentDTO> getAllShelterResidents() {

        return shelterResidentRepository.findAll()
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    //Delete (checkout)
    @Override
    public void deleteShelterResident(String id) {

        ShelterResident resident = shelterResidentRepository.findById(id)
                .orElseThrow(() -> new CustomException("Resident not found"));

        //🔥 Reduce occupancy
        Shelter shelter = resident.getShelter();
        shelter.setCurrentOccupancy(shelter.getCurrentOccupancy() - 1);

        shelterResidentRepository.delete(resident);
    }

    //Entity >>>> DTO
    private ShelterResidentDTO convertToDTO(ShelterResident resident) {

        ShelterResidentDTO dto = new ShelterResidentDTO();

        dto.setId(resident.getId());
        dto.setName(resident.getName());
        dto.setCheckInTime(resident.getCheckInTime());
        dto.setShelterId(resident.getShelter().getId());
        dto.setCreatedAt(resident.getCreatedAt());
        dto.setUpdatedAt(resident.getUpdatedAt());

        return dto;
    }
}