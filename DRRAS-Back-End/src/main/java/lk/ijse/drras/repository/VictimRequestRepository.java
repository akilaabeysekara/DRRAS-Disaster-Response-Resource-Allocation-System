package lk.ijse.drras.repository;

import lk.ijse.drras.entity.VictimRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface VictimRequestRepository extends JpaRepository<VictimRequest, String> {
}