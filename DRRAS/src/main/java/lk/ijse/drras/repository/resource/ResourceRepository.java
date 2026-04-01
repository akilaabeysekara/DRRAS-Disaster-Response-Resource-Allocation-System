package lk.ijse.drras.repository.resource;

import lk.ijse.drras.entity.resource.Resource;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ResourceRepository extends JpaRepository<Resource, String> {

}