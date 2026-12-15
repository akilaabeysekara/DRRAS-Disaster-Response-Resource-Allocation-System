package lk.ijse.drras.service.distribution.impl;

import lk.ijse.drras.dto.distribution.AidPackageDTO;
import lk.ijse.drras.entity.distribution.AidPackage;
import lk.ijse.drras.exception.CustomException;
import lk.ijse.drras.repository.distribution.AidPackageRepository;
import lk.ijse.drras.service.distribution.AidPackageService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;
import java.util.UUID;
import lk.ijse.drras.util.PageResponse;
import org.springframework.data.domain.Pageable;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AidPackageServiceImpl implements AidPackageService {

    private final AidPackageRepository aidPackageRepository;

    //Create aid package
    @Override
    public AidPackageDTO createAidPackage(AidPackageDTO dto) {

        AidPackage aidPackage = new AidPackage();

        aidPackage.setName(dto.getName());
        aidPackage.setType(dto.getType());
        aidPackage.setDescription(dto.getDescription());

        AidPackage saved = aidPackageRepository.save(aidPackage);

        return convertToDTO(saved);
    }

    //Update aid package
    @Override
    public AidPackageDTO updateAidPackage(UUID id, AidPackageDTO dto) {

        AidPackage aidPackage = aidPackageRepository.findById(id)
                .orElseThrow(() -> new CustomException("Aid package not found"));

        if (dto.getName() != null) {
            aidPackage.setName(dto.getName());
        }

        if (dto.getType() != null) {
            aidPackage.setType(dto.getType());
        }

        if (dto.getDescription() != null) {
            aidPackage.setDescription(dto.getDescription());
        }

        AidPackage updated = aidPackageRepository.save(aidPackage);

        return convertToDTO(updated);
    }

    //Get by ID
    @Override
    public AidPackageDTO getAidPackageById(UUID id) {

        AidPackage aidPackage = aidPackageRepository.findById(id)
                .orElseThrow(() -> new CustomException("Aid package not found"));

        return convertToDTO(aidPackage);
    }

    //Get all
    @Override
    public List<AidPackageDTO> getAllAidPackages() {

        return aidPackageRepository.findAll()
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<AidPackageDTO> pageAidPackages(Pageable pageable) {
        return PageResponse.of(aidPackageRepository.findAll(pageable), this::convertToDTO);
    }

    //Delete
    @Override
    public void deleteAidPackage(UUID id) {

        AidPackage aidPackage = aidPackageRepository.findById(id)
                .orElseThrow(() -> new CustomException("Aid package not found"));

        aidPackageRepository.delete(aidPackage);
    }

    //Entity >>>> DTO
    private AidPackageDTO convertToDTO(AidPackage aidPackage) {

        AidPackageDTO dto = new AidPackageDTO();

        dto.setId(aidPackage.getId().toString());
        dto.setName(aidPackage.getName());
        dto.setType(aidPackage.getType());
        dto.setDescription(aidPackage.getDescription());
        dto.setCreatedAt(aidPackage.getCreatedAt());
        dto.setUpdatedAt(aidPackage.getUpdatedAt());

        return dto;
    }
}