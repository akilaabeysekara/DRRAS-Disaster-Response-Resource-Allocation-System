package lk.ijse.drras.service.impl;

import lk.ijse.drras.dto.AidDistributionDTO;
import lk.ijse.drras.entity.AidDistribution;
import lk.ijse.drras.entity.AidPackage;
import lk.ijse.drras.entity.VictimRequest;
import lk.ijse.drras.exception.CustomException;
import lk.ijse.drras.repository.AidDistributionRepository;
import lk.ijse.drras.repository.AidPackageRepository;
import lk.ijse.drras.repository.VictimRequestRepository;
import lk.ijse.drras.service.AidDistributionService;
import lk.ijse.drras.util.IdGenerator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AidDistributionServiceImpl implements AidDistributionService {

    private final AidDistributionRepository aidDistributionRepository;
    private final AidPackageRepository aidPackageRepository;
    private final VictimRequestRepository victimRequestRepository;
    private final IdGenerator idGenerator;

    //Create
    @Override
    public AidDistributionDTO createAidDistribution(AidDistributionDTO dto) {

        AidPackage aidPackage = aidPackageRepository.findById(dto.getAidPackageId())
                .orElseThrow(() -> new CustomException("Aid package not found"));

        VictimRequest victimRequest = victimRequestRepository.findById(dto.getVictimRequestId())
                .orElseThrow(() -> new CustomException("Victim request not found"));

        AidDistribution distribution = new AidDistribution();

        distribution.setId(idGenerator.generate("aid_distribution", "ADS"));
        distribution.setPackageCount(dto.getPackageCount());
        distribution.setAidPackage(aidPackage);
        distribution.setVictimRequest(victimRequest);

        AidDistribution saved = aidDistributionRepository.save(distribution);

        return convertToDTO(saved);
    }

    //Update
    @Override
    public AidDistributionDTO updateAidDistribution(String id, AidDistributionDTO dto) {

        AidDistribution distribution = aidDistributionRepository.findById(id)
                .orElseThrow(() -> new CustomException("Aid distribution not found"));

        if (dto.getPackageCount() != null) {
            distribution.setPackageCount(dto.getPackageCount());
        }

        if (dto.getAidPackageId() != null &&
                !dto.getAidPackageId().equals(distribution.getAidPackage().getId())) {

            AidPackage aidPackage = aidPackageRepository.findById(dto.getAidPackageId())
                    .orElseThrow(() -> new CustomException("Aid package not found"));

            distribution.setAidPackage(aidPackage);
        }

        if (dto.getVictimRequestId() != null &&
                !dto.getVictimRequestId().equals(distribution.getVictimRequest().getId())) {

            VictimRequest victimRequest = victimRequestRepository.findById(dto.getVictimRequestId())
                    .orElseThrow(() -> new CustomException("Victim request not found"));

            distribution.setVictimRequest(victimRequest);
        }

        AidDistribution updated = aidDistributionRepository.save(distribution);

        return convertToDTO(updated);
    }

    //Get by ID
    @Override
    public AidDistributionDTO getAidDistributionById(String id) {

        AidDistribution distribution = aidDistributionRepository.findById(id)
                .orElseThrow(() -> new CustomException("Aid distribution not found"));

        return convertToDTO(distribution);
    }

    //Get all
    @Override
    public List<AidDistributionDTO> getAllAidDistributions() {

        return aidDistributionRepository.findAll()
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    //Delete
    @Override
    public void deleteAidDistribution(String id) {

        AidDistribution distribution = aidDistributionRepository.findById(id)
                .orElseThrow(() -> new CustomException("Aid distribution not found"));

        aidDistributionRepository.delete(distribution);
    }

    //Convert Entity -> DTO
    private AidDistributionDTO convertToDTO(AidDistribution distribution) {

        AidDistributionDTO dto = new AidDistributionDTO();

        dto.setId(distribution.getId());
        dto.setPackageCount(distribution.getPackageCount());
        dto.setAidPackageId(distribution.getAidPackage().getId());
        dto.setVictimRequestId(distribution.getVictimRequest().getId());
        dto.setCreatedAt(distribution.getCreatedAt());
        dto.setUpdatedAt(distribution.getUpdatedAt());

        return dto;
    }
}