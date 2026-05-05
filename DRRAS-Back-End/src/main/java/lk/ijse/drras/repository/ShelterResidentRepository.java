package lk.ijse.drras.repository;

import lk.ijse.drras.entity.ShelterResident;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ShelterResidentRepository extends JpaRepository<ShelterResident, String> {
}