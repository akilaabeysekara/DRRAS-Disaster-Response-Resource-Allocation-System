package lk.ijse.drras.repository.disaster;

import lk.ijse.drras.entity.disaster.DisasterEvent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DisasterEventRepository extends JpaRepository<DisasterEvent, String> {

    //Find active disasters
    List<DisasterEvent> findByIsActiveTrue();

}