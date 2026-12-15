package lk.ijse.drras.service.distribution;

import lk.ijse.drras.dto.distribution.AidDistributionDTO;
import lk.ijse.drras.dto.distribution.DistributionEventDTO;
import lk.ijse.drras.dto.distribution.DistributionLineDTO;
import lk.ijse.drras.dto.distribution.HandoverConfirmDTO;
import lk.ijse.drras.dto.victim.VictimRequestDTO;

import java.util.List;
import java.util.UUID;
import lk.ijse.drras.util.PageResponse;
import org.springframework.data.domain.Pageable;

public interface AidDistributionService {

    AidDistributionDTO createAidDistribution(AidDistributionDTO dto);

    AidDistributionDTO updateAidDistribution(UUID id, AidDistributionDTO dto);

    AidDistributionDTO dispatch(UUID id);

    AidDistributionDTO deliver(UUID id);

    AidDistributionDTO confirm(UUID id);

    AidDistributionDTO confirm(UUID id, HandoverConfirmDTO handover);

    List<DistributionLineDTO> getLines(UUID id);

    AidDistributionDTO cancel(UUID id);

    AidDistributionDTO getAidDistributionById(UUID id);

    List<AidDistributionDTO> getAllAidDistributions();

    PageResponse<AidDistributionDTO> pageAidDistributions(Pageable pageable);

    List<VictimRequestDTO> getPriorityCandidates();

    List<DistributionEventDTO> getDistributionHistory(UUID id);

    void deleteAidDistribution(UUID id);
}