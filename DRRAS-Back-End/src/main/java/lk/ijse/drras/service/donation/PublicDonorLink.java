package lk.ijse.drras.service.donation;

import lk.ijse.drras.entity.donation.Donor;
import lk.ijse.drras.entity.user.User;
import lk.ijse.drras.enums.UserRole;
import lk.ijse.drras.exception.CustomException;
import lk.ijse.drras.repository.donation.DonorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * A public account is the donor. Name, email, and phone stay the account's own values.
 */
@Component
@RequiredArgsConstructor
public class PublicDonorLink {

    private final DonorRepository donorRepository;

    @Transactional
    public Donor ensure(User user) {
        if (user == null || user.getRole() != UserRole.PUBLIC) {
            return null;
        }
        Donor donor = donorRepository.findByUser_Id(user.getId()).orElse(null);
        if (donor == null) {
            donor = donorRepository.findByEmail(user.getEmail()).orElseGet(Donor::new);
            if (donor.getUser() != null && !donor.getUser().getId().equals(user.getId())) {
                throw new CustomException("Email already exists");
            }
            donor.setUser(user);
        }
        donor.setName(user.getUsername());
        donor.setEmail(user.getEmail());
        donor.setPhone(user.getPhone());
        return donorRepository.save(donor);
    }
}
