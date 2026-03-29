package lk.ijse.drras.repository;

import lk.ijse.drras.entity.person.Recipient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RecipientRepository extends JpaRepository<Recipient, String> {

    Optional<Recipient> findByQrCodeId(String qrCodeId);

    boolean existsByQrCodeId(String qrCodeId);

}
