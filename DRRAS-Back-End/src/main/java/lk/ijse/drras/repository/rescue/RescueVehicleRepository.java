package lk.ijse.drras.repository.rescue;

import lk.ijse.drras.entity.rescue.RescueVehicle;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RescueVehicleRepository extends JpaRepository<RescueVehicle, String> {

    //Find vehicle by registration number
    boolean existsByRegistrationNumber(String registrationNumber);

}