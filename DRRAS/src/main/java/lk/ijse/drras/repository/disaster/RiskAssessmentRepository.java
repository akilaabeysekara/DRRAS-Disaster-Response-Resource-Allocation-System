package lk.ijse.drras.repository.disaster;

import lk.ijse.drras.entity.disaster.RiskAssessment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RiskAssessmentRepository extends JpaRepository<RiskAssessment, String> {

    //Find risk assessments by disaster
    List<RiskAssessment> findByDisasterEvent_Id(String disasterEventId);

    //Find risk assessments by location
    List<RiskAssessment> findByLocation_Id(String locationId);
}