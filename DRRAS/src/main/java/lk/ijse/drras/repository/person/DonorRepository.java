package lk.ijse.drras.repository.person;

import lk.ijse.drras.entity.person.Donor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DonorRepository extends JpaRepository<Donor, String> {

    //Check email already exists
    boolean existsByEmail(String email);

}