package lk.ijse.drras.service.disaster.impl;

import lombok.RequiredArgsConstructor;
import lk.ijse.drras.dto.disaster.riskassessment.*;
import lk.ijse.drras.entity.disaster.RiskAssessment;
import lk.ijse.drras.mapper.disaster.RiskAssessmentMapper;
import lk.ijse.drras.repository.disaster.RiskAssessmentRepository;
import lk.ijse.drras.service.disaster.RiskAssessmentService;
import lk.ijse.drras.util.IdGenerator;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RiskAssessmentServiceImpl implements RiskAssessmentService {

    private final RiskAssessmentRepository repository;
    private final RiskAssessmentMapper mapper;
    private final IdGenerator idGenerator;

    //Create new risk assessment
    @Override
    public RiskAssessmentResponseDTO createRiskAssessment(RiskAssessmentCreateDTO dto) {

        //Convert DTO to entity
        RiskAssessment entity = mapper.toEntity(dto);

        //Generate custom ID
        entity.setId(idGenerator.generate("risk_assessment", "RSK"));

        //Save to database
        RiskAssessment saved = repository.save(entity);

        //Return response
        return mapper.toResponseDTO(saved);
    }

    //Update existing risk assessment
    @Override
    public RiskAssessmentResponseDTO updateRiskAssessment(RiskAssessmentUpdateDTO dto) {

        //Find existing entity
        RiskAssessment entity = repository.findById(dto.getId())
                .orElseThrow(() -> new RuntimeException("RiskAssessment not found"));

        //Update fields
        mapper.updateEntity(dto, entity);

        //Save updated entity
        RiskAssessment updated = repository.save(entity);

        return mapper.toResponseDTO(updated);
    }

    //Get single risk assessment
    @Override
    public RiskAssessmentResponseDTO getRiskAssessment(String id) {

        RiskAssessment entity = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("RiskAssessment not found"));

        return mapper.toResponseDTO(entity);
    }

    //Get all risk assessments
    @Override
    public List<RiskAssessmentResponseDTO> getAllRiskAssessments() {

        List<RiskAssessment> list = repository.findAll();

        return mapper.toResponseDTOList(list);
    }

    //Delete risk assessment
    @Override
    public void deleteRiskAssessment(String id) {

        RiskAssessment entity = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("RiskAssessment not found"));

        repository.delete(entity);
    }
}