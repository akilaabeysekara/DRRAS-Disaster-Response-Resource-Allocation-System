package lk.ijse.drras.service.aid;

import lk.ijse.drras.dto.aid.aiddistribution.AidDistributionCreateDTO;
import lk.ijse.drras.dto.aid.aiddistribution.AidDistributionResponseDTO;
import lk.ijse.drras.dto.aid.aiddistribution.AidDistributionUpdateDTO;

import java.util.List;

public interface AidDistributionService {

    //Create new aid distribution
    AidDistributionResponseDTO create(AidDistributionCreateDTO dto);

    //Get distribution by id
    AidDistributionResponseDTO getById(String id);

    //Get all distributions
    List<AidDistributionResponseDTO> getAll();

    //Update distribution
    AidDistributionResponseDTO update(String id, AidDistributionUpdateDTO dto);

    //Delete distribution
    void delete(String id);
}