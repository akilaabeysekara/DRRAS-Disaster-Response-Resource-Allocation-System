package lk.ijse.drras.service.disaster.impl;

import lk.ijse.drras.dto.disaster.DamageReportDTO;
import lk.ijse.drras.entity.disaster.DamageReport;
import lk.ijse.drras.entity.disaster.DisasterEvent;
import lk.ijse.drras.exception.CustomException;
import lk.ijse.drras.repository.disaster.DamageReportRepository;
import lk.ijse.drras.repository.disaster.DisasterEventRepository;
import lk.ijse.drras.service.disaster.DamageReportService;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;
import java.util.UUID;
import lk.ijse.drras.util.PageResponse;
import org.springframework.data.domain.Pageable;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class
DamageReportImpl implements DamageReportService {

    private final DamageReportRepository damageReportRepository;
    private final DisasterEventRepository disasterEventRepository;
    private final ModelMapper modelMapper;

    //Create damage report
    @Override
    public DamageReportDTO createDamageReport(DamageReportDTO dto) {

        //Check if disaster event exists
        DisasterEvent disasterEvent = disasterEventRepository.findById(UUID.fromString(dto.getDisasterEventId()))
                .orElseThrow(() -> new CustomException("Disaster event not found"));

        DamageReport damageReport = modelMapper.map(dto, DamageReport.class);

        damageReport.setDisasterEvent(disasterEvent);

        DamageReport savedDamageReport = damageReportRepository.save(damageReport);

        return convertToDTO(savedDamageReport);
    }

    //Update damage report
    @Override
    public DamageReportDTO updateDamageReport(UUID id, DamageReportDTO dto) {

        DamageReport damageReport = damageReportRepository.findById(id)
                .orElseThrow(() -> new CustomException("Damage report not found"));

        //Update fields safely
        if (dto.getDamageType() != null) {
            damageReport.setDamageType(dto.getDamageType());
        }

        if (dto.getDescription() != null) {
            damageReport.setDescription(dto.getDescription());
        }

        if (dto.getAffectedFacilities() != null) {
            damageReport.setAffectedFacilities(dto.getAffectedFacilities());
        }

        if (dto.getEstimatedCost() != null) {
            damageReport.setEstimatedCost(dto.getEstimatedCost());
        }

        if (dto.getDisasterEventId() != null) {
            DisasterEvent disasterEvent = disasterEventRepository.findById(UUID.fromString(dto.getDisasterEventId()))
                    .orElseThrow(() -> new CustomException("Disaster event not found"));
            damageReport.setDisasterEvent(disasterEvent);
        }

        DamageReport updatedDamageReport = damageReportRepository.save(damageReport);

        return convertToDTO(updatedDamageReport);
    }

    //Get damage report by ID
    @Override
    public DamageReportDTO getDamageReportById(UUID id) {

        DamageReport damageReport = damageReportRepository.findById(id)
                .orElseThrow(() -> new CustomException("Damage report not found"));

        return convertToDTO(damageReport);
    }

    //Get all damage reports
    @Override
    public List<DamageReportDTO> getAllDamageReports() {

        return damageReportRepository.findAll()
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<DamageReportDTO> pageDamageReports(Pageable pageable) {
        return PageResponse.of(damageReportRepository.findAll(pageable), this::convertToDTO);
    }

    //Delete damage report
    @Override
    public void deleteDamageReport(UUID id) {

        DamageReport damageReport = damageReportRepository.findById(id)
                .orElseThrow(() -> new CustomException("Damage report not found"));

        damageReportRepository.delete(damageReport);
    }

    //Convert Entity -> DTO
    private DamageReportDTO convertToDTO(DamageReport damageReport) {

        DamageReportDTO dto = new DamageReportDTO();

        dto.setId(damageReport.getId().toString());
        dto.setDamageType(damageReport.getDamageType());
        dto.setDescription(damageReport.getDescription());
        dto.setAffectedFacilities(damageReport.getAffectedFacilities());
        dto.setEstimatedCost(damageReport.getEstimatedCost());
        dto.setDisasterEventId(damageReport.getDisasterEvent().getId().toString());
        dto.setCreatedAt(damageReport.getCreatedAt());
        dto.setUpdatedAt(damageReport.getUpdatedAt());

        return dto;
    }
}