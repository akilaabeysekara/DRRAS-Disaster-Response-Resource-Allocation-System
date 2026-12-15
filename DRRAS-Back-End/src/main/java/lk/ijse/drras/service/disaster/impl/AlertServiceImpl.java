package lk.ijse.drras.service.disaster.impl;

import lk.ijse.drras.dto.disaster.AlertDTO;
import lk.ijse.drras.entity.disaster.Alert;
import lk.ijse.drras.entity.disaster.DisasterEvent;
import lk.ijse.drras.exception.CustomException;
import lk.ijse.drras.repository.disaster.AlertRepository;
import lk.ijse.drras.repository.disaster.DisasterEventRepository;
import lk.ijse.drras.service.disaster.AlertService;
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
public class AlertServiceImpl implements AlertService {

    private final AlertRepository alertRepository;
    private final DisasterEventRepository disasterEventRepository;
    private final ModelMapper modelMapper;

    @Override
    public AlertDTO createAlert(AlertDTO dto) {

        // Verify disaster event exists
        DisasterEvent disasterEvent = disasterEventRepository.findById(UUID.fromString(dto.getDisasterEventId()))
                .orElseThrow(() -> new CustomException("Disaster event not found"));

        Alert alert = modelMapper.map(dto, Alert.class);
        alert.setDisasterEvent(disasterEvent);

        // Set default active state if not provided
        if (alert.getActive() == null) {
            alert.setActive(true);
        }

        Alert savedAlert = alertRepository.save(alert);
        return convertToDTO(savedAlert);
    }

    @Override
    public AlertDTO updateAlert(UUID id, AlertDTO dto) {

        Alert alert = alertRepository.findById(id)
                .orElseThrow(() -> new CustomException("Alert not found"));

        // Update disaster event if changed
        if (dto.getDisasterEventId() != null &&
                !dto.getDisasterEventId().equals(alert.getDisasterEvent().getId().toString())) {

            DisasterEvent disasterEvent = disasterEventRepository.findById(UUID.fromString(dto.getDisasterEventId()))
                    .orElseThrow(() -> new CustomException("Disaster event not found"));

            alert.setDisasterEvent(disasterEvent);
        }

        // Update fields safely
        if (dto.getTitle() != null) {
            alert.setTitle(dto.getTitle());
        }

        if (dto.getMessage() != null) {
            alert.setMessage(dto.getMessage());
        }

        if (dto.getSeverity() != null) {
            alert.setSeverity(dto.getSeverity());
        }

        if (dto.getActive() != null) {
            alert.setActive(dto.getActive());
        }

        Alert updatedAlert = alertRepository.save(alert);
        return convertToDTO(updatedAlert);
    }

    @Override
    public AlertDTO getAlertById(UUID id) {

        Alert alert = alertRepository.findById(id)
                .orElseThrow(() -> new CustomException("Alert not found"));

        return convertToDTO(alert);
    }

    @Override
    public List<AlertDTO> getAllAlerts() {

        return alertRepository.findAll()
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<AlertDTO> pageAlerts(Pageable pageable) {
        return PageResponse.of(alertRepository.findAll(pageable), this::convertToDTO);
    }

    @Override
    public List<AlertDTO> getActiveAlerts() {

        return alertRepository.findByActiveTrue()
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<AlertDTO> pageActiveAlerts(Pageable pageable) {
        return PageResponse.of(alertRepository.findByActiveTrue(pageable), this::convertToDTO);
    }

    @Override
    public void deleteAlert(UUID id) {

        Alert alert = alertRepository.findById(id)
                .orElseThrow(() -> new CustomException("Alert not found"));

        alertRepository.delete(alert);
    }

    // Convert Entity -> DTO
    private AlertDTO convertToDTO(Alert alert) {

        AlertDTO dto = new AlertDTO();
        dto.setId(alert.getId().toString());
        dto.setTitle(alert.getTitle());
        dto.setMessage(alert.getMessage());
        dto.setSeverity(alert.getSeverity());
        dto.setDisasterEventId(alert.getDisasterEvent().getId().toString());
        dto.setActive(alert.getActive());
        dto.setCreatedAt(alert.getCreatedAt());
        dto.setUpdatedAt(alert.getUpdatedAt());

        return dto;
    }
}