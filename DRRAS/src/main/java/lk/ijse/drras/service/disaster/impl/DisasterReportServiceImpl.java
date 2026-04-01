package lk.ijse.drras.service.disaster.impl;

import lombok.RequiredArgsConstructor;
import lk.ijse.drras.dto.disaster.disasterreport.*;
import lk.ijse.drras.entity.disaster.DisasterReport;
import lk.ijse.drras.mapper.disaster.DisasterReportMapper;
import lk.ijse.drras.repository.disaster.DisasterReportRepository;
import lk.ijse.drras.service.disaster.DisasterReportService;
import lk.ijse.drras.util.IdGenerator;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DisasterReportServiceImpl implements DisasterReportService {

    private final DisasterReportRepository repository;
    private final DisasterReportMapper mapper;
    private final IdGenerator idGenerator;

    //Create disaster report
    @Override
    public DisasterReportResponseDTO createDisasterReport(DisasterReportCreateDTO dto) {

        //Convert DTO to entity
        DisasterReport report = mapper.toEntity(dto);

        //Generate ID
        report.setId(idGenerator.generate("disaster_report","DSR"));

        //Save to database
        DisasterReport saved = repository.save(report);

        //Return response DTO
        return mapper.toResponseDTO(saved);
    }

    //Update disaster report
    @Override
    public DisasterReportResponseDTO updateDisasterReport(String id, DisasterReportUpdateDTO dto) {

        //Find existing report
        DisasterReport report = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("DisasterReport not found"));

        //Update entity values
        mapper.updateEntity(dto, report);

        //Save updated entity
        DisasterReport updated = repository.save(report);

        return mapper.toResponseDTO(updated);
    }

    //Get report by id
    @Override
    public DisasterReportResponseDTO getDisasterReportById(String id) {

        DisasterReport report = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("DisasterReport not found"));

        return mapper.toResponseDTO(report);
    }

    //Get all reports
    @Override
    public List<DisasterReportResponseDTO> getAllDisasterReports() {

        List<DisasterReport> reports = repository.findAll();

        return mapper.toResponseDTOList(reports);
    }

    //Delete report
    @Override
    public void deleteDisasterReport(String id) {

        if(!repository.existsById(id)){
            throw new RuntimeException("DisasterReport not found");
        }

        repository.deleteById(id);
    }
}