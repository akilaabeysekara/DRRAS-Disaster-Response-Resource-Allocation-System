package lk.ijse.drras.service.impl;

import lk.ijse.drras.dto.ShelterResidentDTO;
import lk.ijse.drras.entity.Shelter;
import lk.ijse.drras.entity.ShelterResident;
import lk.ijse.drras.exception.CustomException;
import lk.ijse.drras.repository.ShelterRepository;
import lk.ijse.drras.repository.ShelterResidentRepository;
import lk.ijse.drras.service.ShelterResidentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ShelterResidentServiceImpl implements ShelterResidentService {

    private final ShelterResidentRepository shelterResidentRepository;
    private final ShelterRepository shelterRepository;

    //Create resident
    @Override
    public ShelterResidentDTO createShelterResident(ShelterResidentDTO dto) {

        Shelter shelter = shelterRepository.findById(UUID.fromString(dto.getShelterId()))
                .orElseThrow(() -> new CustomException("Shelter not found"));

        //🔥 Important rule: capacity check
        if (shelter.getCurrentOccupancy() >= shelter.getCapacity()) {
            throw new CustomException("Shelter is full");
        }

        ShelterResident resident = new ShelterResident();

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
    public ShelterResidentDTO getShelterResidentById(UUID id) {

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
    public void deleteShelterResident(UUID id) {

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

        dto.setId(resident.getId().toString());
        dto.setName(resident.getName());
        dto.setCheckInTime(resident.getCheckInTime());
        dto.setShelterId(resident.getShelter().getId().toString());
        dto.setCreatedAt(resident.getCreatedAt());
        dto.setUpdatedAt(resident.getUpdatedAt());

        return dto;
    }
}