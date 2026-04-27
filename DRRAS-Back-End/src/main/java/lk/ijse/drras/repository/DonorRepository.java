package lk.ijse.drras.repository;

import lk.ijse.drras.entity.Donor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DonorRepository extends JpaRepository<Donor, String> {

    boolean existsByEmail(String email);
}