package lk.ijse.drras.repository.operation;

import lk.ijse.drras.entity.operation.CommunicationLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CommunicationLogRepository extends JpaRepository<CommunicationLog, String> {

}