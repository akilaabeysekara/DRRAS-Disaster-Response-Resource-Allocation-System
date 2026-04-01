package lk.ijse.drras.repository.disaster;

import lk.ijse.drras.entity.disaster.DisasterReport;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DisasterReportRepository extends JpaRepository<DisasterReport, String> {

    //This repository handles DisasterReport database operations

}