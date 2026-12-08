package lk.ijse.drras.repository;

import lk.ijse.drras.entity.Donor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface DonorRepository extends JpaRepository<Donor, UUID> {

    boolean existsByEmail(String email);

    Optional<Donor> findByEmail(String email);

    Optional<Donor> findByUser_Id(UUID userId);
}