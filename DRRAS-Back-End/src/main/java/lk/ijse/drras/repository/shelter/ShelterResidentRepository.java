package lk.ijse.drras.repository.shelter;

import lk.ijse.drras.entity.shelter.ShelterResident;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ShelterResidentRepository extends JpaRepository<ShelterResident, String> {

    //Find residents by shelter
    List<ShelterResident> findByShelterId(String shelterId);

    //Find residents by recipient
    List<ShelterResident> findByRecipientId(String recipientId);

}