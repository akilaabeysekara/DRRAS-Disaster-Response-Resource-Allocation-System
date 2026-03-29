package lk.ijse.drras.repository.rescue;

import lk.ijse.drras.entity.rescue.VictimRequest;
import lk.ijse.drras.enums.disaster.PriorityLevel;
import lk.ijse.drras.enums.rescue.RequestStatus;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface VictimRequestRepository extends JpaRepository<VictimRequest, String> {

    // find requests by status
    List<VictimRequest> findByStatus(RequestStatus status);

    // find requests by priority
    List<VictimRequest> findByPriorityLevel(PriorityLevel priorityLevel);

    // find requests for a disaster event
    List<VictimRequest> findByDisasterEvent_Id(String disasterEventId);

    // find requests assigned to a rescue team
    List<VictimRequest> findByRescueTeam_Id(String rescueTeamId);

    // find requests by disaster zone
    List<VictimRequest> findByDisasterZone_Id(String disasterZoneId);

    // find requests by recipient
    List<VictimRequest> findByRecipient_Id(String recipientId);

    // find requests by status and disaster
    List<VictimRequest> findByStatusAndDisasterEvent_Id(RequestStatus status, String disasterEventId);

    // find requests sorted by severity score
    List<VictimRequest> findAllByOrderBySeverityScoreDesc();

    // find requests sorted by priority then severity
    List<VictimRequest> findAllByOrderByPriorityLevelDescSeverityScoreDesc();

}