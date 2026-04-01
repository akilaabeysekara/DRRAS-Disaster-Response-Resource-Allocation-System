package lk.ijse.drras.repository;

import lk.ijse.drras.entity.DisasterEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DisasterEventRepository extends JpaRepository<DisasterEvent, String> {
}
