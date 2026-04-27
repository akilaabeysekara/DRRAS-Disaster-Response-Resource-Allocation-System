package lk.ijse.drras.service;

import lk.ijse.drras.dto.AidDistributionDTO;

import java.util.List;

public interface AidDistributionService {

    AidDistributionDTO createAidDistribution(AidDistributionDTO dto);

    AidDistributionDTO updateAidDistribution(String id, AidDistributionDTO dto);

    AidDistributionDTO getAidDistributionById(String id);

    List<AidDistributionDTO> getAllAidDistributions();

    void deleteAidDistribution(String id);
}