package lk.ijse.drras.service.impl;
import lk.ijse.drras.service.donation.PublicDonorLink;


import lk.ijse.drras.entity.donation.Donor;
import lk.ijse.drras.entity.user.User;
import lk.ijse.drras.enums.UserRole;
import lk.ijse.drras.repository.donation.DonorRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PublicDonorLinkTest {

    @Mock
    private DonorRepository donorRepository;

    @InjectMocks
    private PublicDonorLink link;

    @Test
    void publicAccountBecomesTheDonor() {
        User user = new User();
        user.setId(UUID.fromString("cccccccc-cccc-cccc-cccc-ccccccccccc1"));
        user.setRole(UserRole.PUBLIC);
        user.setUsername("public_one");
        user.setEmail("public@drras.dev");
        user.setPhone("0771234567");
        when(donorRepository.findByUser_Id(user.getId())).thenReturn(Optional.empty());
        when(donorRepository.findByEmail(user.getEmail())).thenReturn(Optional.empty());
        when(donorRepository.save(org.mockito.ArgumentMatchers.any(Donor.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Donor donor = link.ensure(user);

        ArgumentCaptor<Donor> saved = ArgumentCaptor.forClass(Donor.class);
        verify(donorRepository).save(saved.capture());
        assertThat(saved.getValue().getUser()).isSameAs(user);
        assertThat(donor.getName()).isEqualTo("public_one");
        assertThat(donor.getEmail()).isEqualTo("public@drras.dev");
        assertThat(donor.getPhone()).isEqualTo("0771234567");
    }

    @Test
    void officerAccountIsNotTurnedIntoADonor() {
        User user = new User();
        user.setRole(UserRole.OFFICER);

        assertThat(link.ensure(user)).isNull();
    }
}
