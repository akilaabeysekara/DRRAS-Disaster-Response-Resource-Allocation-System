package lk.ijse.drras.service.impl;

import lk.ijse.drras.dto.VictimRequestDTO;
import lk.ijse.drras.entity.DisasterEvent;
import lk.ijse.drras.entity.GeoLocation;
import lk.ijse.drras.entity.VictimRequest;
import lk.ijse.drras.enums.PriorityLevel;
import lk.ijse.drras.exception.CustomException;
import lk.ijse.drras.repository.DisasterEventRepository;
import lk.ijse.drras.repository.GeoLocationRepository;
import lk.ijse.drras.repository.VictimRequestRepository;
import lk.ijse.drras.service.SeverityScoringService;
import lk.ijse.drras.service.VictimRequestService;
import lk.ijse.drras.util.IdGenerator;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class VictimRequestServiceImpl implements VictimRequestService {

    private final VictimRequestRepository victimRequestRepository;
    private final DisasterEventRepository disasterEventRepository;
    private final GeoLocationRepository geoLocationRepository;
    private final SeverityScoringService severityScoringService;
    private final ModelMapper modelMapper;
    private final IdGenerator idGenerator;

    //Create victim request
    @Override
    public VictimRequestDTO createVictimRequest(VictimRequestDTO dto) {

        //Validate disaster event exists
        DisasterEvent disasterEvent = disasterEventRepository.findById(dto.getDisasterEventId())
                .orElseThrow(() -> new CustomException("Disaster event not found"));

        //Validate location exists
        GeoLocation location = geoLocationRepository.findById(dto.getLocationId())
                .orElseThrow(() -> new CustomException("Location not found"));

        VictimRequest victimRequest = modelMapper.map(dto, VictimRequest.class);

        victimRequest.setId(idGenerator.generate("victim_requests", "VRQ"));
        victimRequest.setDisasterEvent(disasterEvent);
        victimRequest.setLocation(location);

        //Calculate severity score
        double score = severityScoringService.calculateSeverity(
                dto.getEmergencyType(),
                dto.getCondition(),
                dto.getNumberOfPeople()
        );
        victimRequest.setSeverityScore(score);

        //Calculate priority
        PriorityLevel priority = severityScoringService.calculatePriority(score);
        victimRequest.setPriorityLevel(priority);

        VictimRequest savedRequest = victimRequestRepository.save(victimRequest);

        return convertToDTO(savedRequest);
    }

    //Update victim request
    @Override
    public VictimRequestDTO updateVictimRequest(String id, VictimRequestDTO dto) {

        VictimRequest victimRequest = victimRequestRepository.findById(id)
                .orElseThrow(() -> new CustomException("Victim request not found"));

        //Track if severity-affecting fields are updated
        boolean recalculateSeverity = false;

        //Update fields safely
        if (dto.getEmergencyType() != null) {
            victimRequest.setEmergencyType(dto.getEmergencyType());
            recalculateSeverity = true;
        }

        if (dto.getAssistanceType() != null) {
            victimRequest.setAssistanceType(dto.getAssistanceType());
        }

        if (dto.getDescription() != null) {
            victimRequest.setDescription(dto.getDescription());
        }

        if (dto.getNumberOfPeople() != null) {
            victimRequest.setNumberOfPeople(dto.getNumberOfPeople());
            recalculateSeverity = true;
        }

        if (dto.getCondition() != null) {
            victimRequest.setCondition(dto.getCondition());
            recalculateSeverity = true;
        }

        if (dto.getContactName() != null) {
            victimRequest.setContactName(dto.getContactName());
        }

        if (dto.getContactNumber() != null) {
            victimRequest.setContactNumber(dto.getContactNumber());
        }

        if (dto.getStatus() != null) {
            victimRequest.setStatus(dto.getStatus());
        }

        //Update disaster event if provided
        if (dto.getDisasterEventId() != null && !dto.getDisasterEventId().equals(victimRequest.getDisasterEvent().getId())) {
            DisasterEvent disasterEvent = disasterEventRepository.findById(dto.getDisasterEventId())
                    .orElseThrow(() -> new CustomException("Disaster event not found"));
            victimRequest.setDisasterEvent(disasterEvent);
        }

        //Update location if provided
        if (dto.getLocationId() != null && !dto.getLocationId().equals(victimRequest.getLocation().getId())) {
            GeoLocation location = geoLocationRepository.findById(dto.getLocationId())
                    .orElseThrow(() -> new CustomException("Location not found"));
            victimRequest.setLocation(location);
        }

        //Recalculate severity score and priority if relevant fields changed
        if (recalculateSeverity) {
            double score = severityScoringService.calculateSeverity(
                    victimRequest.getEmergencyType(),
                    victimRequest.getCondition(),
                    victimRequest.getNumberOfPeople()
            );
            victimRequest.setSeverityScore(score);

            PriorityLevel priority = severityScoringService.calculatePriority(score);
            victimRequest.setPriorityLevel(priority);
        }

        VictimRequest updatedRequest = victimRequestRepository.save(victimRequest);

        return convertToDTO(updatedRequest);
    }

    //Get victim request by ID
    @Override
    public VictimRequestDTO getVictimRequestById(String id) {

        VictimRequest victimRequest = victimRequestRepository.findById(id)
                .orElseThrow(() -> new CustomException("Victim request not found"));

        return convertToDTO(victimRequest);
    }

    //Get all victim requests
    @Override
    public List<VictimRequestDTO> getAllVictimRequests() {

        return victimRequestRepository.findAll()
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    //Delete victim request
    @Override
    public void deleteVictimRequest(String id) {

        VictimRequest victimRequest = victimRequestRepository.findById(id)
                .orElseThrow(() -> new CustomException("Victim request not found"));

        victimRequestRepository.delete(victimRequest);
    }

    //Convert Entity -> DTO
    private VictimRequestDTO convertToDTO(VictimRequest victimRequest) {

        VictimRequestDTO dto = new VictimRequestDTO();

        dto.setId(victimRequest.getId());
        dto.setEmergencyType(victimRequest.getEmergencyType());
        dto.setAssistanceType(victimRequest.getAssistanceType());
        dto.setDescription(victimRequest.getDescription());
        dto.setNumberOfPeople(victimRequest.getNumberOfPeople());
        dto.setCondition(victimRequest.getCondition());
        dto.setContactName(victimRequest.getContactName());
        dto.setContactNumber(victimRequest.getContactNumber());
        dto.setSeverityScore(victimRequest.getSeverityScore());
        dto.setPriorityLevel(victimRequest.getPriorityLevel());
        dto.setStatus(victimRequest.getStatus());
        dto.setDisasterEventId(victimRequest.getDisasterEvent().getId());
        dto.setLocationId(victimRequest.getLocation().getId());
        dto.setCreatedAt(victimRequest.getCreatedAt());
        dto.setUpdatedAt(victimRequest.getUpdatedAt());

        return dto;
    }
}