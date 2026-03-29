package lk.ijse.drras.service.rescue.impl;

import lk.ijse.drras.service.rescue.VictimRequestService;
import lombok.RequiredArgsConstructor;
import lk.ijse.drras.dto.rescue.victimrequest.VictimRequestCreateDTO;
import lk.ijse.drras.dto.rescue.victimrequest.VictimRequestUpdateDTO;
import lk.ijse.drras.dto.rescue.victimrequest.VictimRequestResponseDTO;
import lk.ijse.drras.entity.rescue.VictimRequest;
import lk.ijse.drras.enums.rescue.RequestStatus;
import lk.ijse.drras.mapper.rescue.VictimRequestMapper;
import lk.ijse.drras.repository.rescue.VictimRequestRepository;
import lk.ijse.drras.service.scoring.impl.SeverityScoringServiceImpl;
import lk.ijse.drras.util.IdGenerator;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class VictimRequestServiceImpl implements VictimRequestService {

    private final VictimRequestRepository repository;
    private final VictimRequestMapper mapper;
    private final IdGenerator idGenerator;
    private final SeverityScoringServiceImpl scoringService;

    // CREATE REQUEST
    @Override
    public VictimRequestResponseDTO createRequest(VictimRequestCreateDTO dto) {

        VictimRequest request = mapper.toEntity(dto);

        // generate ID using universal generator
        request.setId(
                idGenerator.generate("victim_request", "VRQ")
        );

        double score = scoringService.calculateSeverity(
                dto.getEmergencyType(),
                dto.getVictimCondition(),
                dto.getNumberOfPeople()
        );

        request.setSeverityScore(score);

        request.setPriorityLevel(
                scoringService.calculatePriority(score)
        );

        request.setStatus(RequestStatus.PENDING);

        repository.save(request);

        return mapper.toResponseDTO(request);
    }


    // UPDATE REQUEST
    @Override
    public VictimRequestResponseDTO updateRequest(String id, VictimRequestUpdateDTO dto) {

        VictimRequest request = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Victim request not found"));

        mapper.updateEntity(dto, request);

        // recalculate severity if data changed
        double score = scoringService.calculateSeverity(
                request.getEmergencyType(),
                request.getVictimCondition(),
                request.getNumberOfPeople()
        );

        request.setSeverityScore(score);
        request.setPriorityLevel(scoringService.calculatePriority(score));

        repository.save(request);

        return mapper.toResponseDTO(request);
    }


    // GET ONE
    @Override
    public VictimRequestResponseDTO getRequestById(String id) {

        VictimRequest request = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Victim request not found"));

        return mapper.toResponseDTO(request);
    }


    // GET ALL
    @Override
    public List<VictimRequestResponseDTO> getAllRequests() {

        return mapper.toResponseDTOList(repository.findAll());
    }


    // PENDING REQUESTS
    @Override
    public List<VictimRequestResponseDTO> getPendingRequests() {

        List<VictimRequest> requests =
                repository.findByStatus(RequestStatus.PENDING);

        return mapper.toResponseDTOList(requests);
    }


    // REQUESTS BY DISASTER
    @Override
    public List<VictimRequestResponseDTO> getRequestsByDisaster(String disasterId) {

        List<VictimRequest> requests =
                repository.findByDisasterEvent_Id(disasterId);

        return mapper.toResponseDTOList(requests);
    }


    // REQUESTS BY TEAM
    @Override
    public List<VictimRequestResponseDTO> getRequestsByTeam(String teamId) {

        List<VictimRequest> requests =
                repository.findByRescueTeam_Id(teamId);

        return mapper.toResponseDTOList(requests);
    }


    // PRIORITY QUEUE
    @Override
    public List<VictimRequestResponseDTO> getPriorityQueue() {

        List<VictimRequest> requests =
                repository.findAllByOrderByPriorityLevelDescSeverityScoreDesc();

        return mapper.toResponseDTOList(requests);
    }


    // DELETE
    @Override
    public void deleteRequest(String id) {

        if (!repository.existsById(id)) {
            throw new RuntimeException("Victim request not found");
        }

        repository.deleteById(id);
    }

}