package lk.ijse.drras.service.impl;

import lk.ijse.drras.dto.ShelterDTO;
import lk.ijse.drras.entity.GeoLocation;
import lk.ijse.drras.entity.Shelter;
import lk.ijse.drras.exception.CustomException;
import lk.ijse.drras.repository.GeoLocationRepository;
import lk.ijse.drras.repository.ShelterRepository;
import lk.ijse.drras.service.ShelterService;
import lk.ijse.drras.util.IdGenerator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ShelterServiceImpl implements ShelterService {

    private final ShelterRepository shelterRepository;
    private final GeoLocationRepository geoLocationRepository;
    private final IdGenerator idGenerator;

    //Create shelter
    @Override
    public ShelterDTO createShelter(ShelterDTO dto) {

        GeoLocation location = geoLocationRepository.findById(dto.getLocationId())
                .orElseThrow(() -> new CustomException("Location not found"));

        Shelter shelter = new Shelter();

        shelter.setId(idGenerator.generate("shelters", "SHL"));
        shelter.setName(dto.getName());
        shelter.setCapacity(dto.getCapacity());
        shelter.setCurrentOccupancy(dto.getCurrentOccupancy());
        shelter.setContactNumber(dto.getContactNumber());
        shelter.setLocation(location);

        Shelter saved = shelterRepository.save(shelter);

        return convertToDTO(saved);
    }

    //Update shelter
    @Override
    public ShelterDTO updateShelter(String id, ShelterDTO dto) {

        Shelter shelter = shelterRepository.findById(id)
                .orElseThrow(() -> new CustomException("Shelter not found"));

        if (dto.getName() != null) {
            shelter.setName(dto.getName());
        }

        if (dto.getCapacity() != null) {
            shelter.setCapacity(dto.getCapacity());
        }

        if (dto.getCurrentOccupancy() != null) {
            shelter.setCurrentOccupancy(dto.getCurrentOccupancy());
        }

        if (dto.getContactNumber() != null) {
            shelter.setContactNumber(dto.getContactNumber());
        }

        if (dto.getLocationId() != null &&
                !dto.getLocationId().equals(shelter.getLocation().getId())) {

            GeoLocation location = geoLocationRepository.findById(dto.getLocationId())
                    .orElseThrow(() -> new CustomException("Location not found"));

            shelter.setLocation(location);
        }

        Shelter updated = shelterRepository.save(shelter);

        return convertToDTO(updated);
    }

    //Get by ID
    @Override
    public ShelterDTO getShelterById(String id) {

        Shelter shelter = shelterRepository.findById(id)
                .orElseThrow(() -> new CustomException("Shelter not found"));

        return convertToDTO(shelter);
    }

    //Get all
    @Override
    public List<ShelterDTO> getAllShelters() {

        return shelterRepository.findAll()
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    //Delete
    @Override
    public void deleteShelter(String id) {

        Shelter shelter = shelterRepository.findById(id)
                .orElseThrow(() -> new CustomException("Shelter not found"));

        shelterRepository.delete(shelter);
    }

    //Entity >>>> DTO
    private ShelterDTO convertToDTO(Shelter shelter) {

        ShelterDTO dto = new ShelterDTO();

        dto.setId(shelter.getId());
        dto.setName(shelter.getName());
        dto.setCapacity(shelter.getCapacity());
        dto.setCurrentOccupancy(shelter.getCurrentOccupancy());
        dto.setContactNumber(shelter.getContactNumber());
        dto.setLocationId(shelter.getLocation().getId());
        dto.setCreatedAt(shelter.getCreatedAt());
        dto.setUpdatedAt(shelter.getUpdatedAt());

        return dto;
    }
}