package lk.ijse.drras.service.aid.impl;

import lombok.RequiredArgsConstructor;
import lk.ijse.drras.dto.aid.aiddistribution.AidDistributionCreateDTO;
import lk.ijse.drras.dto.aid.aiddistribution.AidDistributionResponseDTO;
import lk.ijse.drras.dto.aid.aiddistribution.AidDistributionUpdateDTO;
import lk.ijse.drras.entity.aid.AidDistribution;
import lk.ijse.drras.mapper.aid.AidDistributionMapper;
import lk.ijse.drras.repository.aid.AidDistributionRepository;
import lk.ijse.drras.service.aid.AidDistributionService;
import lk.ijse.drras.util.IdGenerator;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AidDistributionServiceImpl implements AidDistributionService {

    private final AidDistributionRepository repository;
    private final AidDistributionMapper mapper;
    private final IdGenerator idGenerator;

    //Create aid distribution
    @Override
    public AidDistributionResponseDTO create(AidDistributionCreateDTO dto) {

        AidDistribution distribution = mapper.toEntity(dto);

        //Generate ID
        distribution.setId(idGenerator.generate("aid_distribution", "ADS"));

        repository.save(distribution);

        return mapper.toResponse(distribution);
    }

    //Get distribution by id
    @Override
    public AidDistributionResponseDTO getById(String id) {

        AidDistribution distribution = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("AidDistribution not found"));

        return mapper.toResponse(distribution);
    }

    //Get all distributions
    @Override
    public List<AidDistributionResponseDTO> getAll() {

        List<AidDistribution> list = repository.findAll();

        return mapper.toResponseList(list);
    }

    //Update distribution
    @Override
    public AidDistributionResponseDTO update(String id, AidDistributionUpdateDTO dto) {

        AidDistribution distribution = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("AidDistribution not found"));

        //Update entity fields
        mapper.updateEntity(distribution, dto);

        repository.save(distribution);

        return mapper.toResponse(distribution);
    }

    //Delete distribution
    @Override
    public void delete(String id) {

        AidDistribution distribution = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("AidDistribution not found"));

        repository.delete(distribution);
    }
}