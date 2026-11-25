package lk.ijse.drras.service;

import lk.ijse.drras.dto.AidDistributionDTO;

import java.util.List;
import java.util.UUID;

public interface AidDistributionService {

    AidDistributionDTO createAidDistribution(AidDistributionDTO dto);

    AidDistributionDTO updateAidDistribution(UUID id, AidDistributionDTO dto);

    AidDistributionDTO getAidDistributionById(UUID id);

    List<AidDistributionDTO> getAllAidDistributions();

    void deleteAidDistribution(UUID id);
}