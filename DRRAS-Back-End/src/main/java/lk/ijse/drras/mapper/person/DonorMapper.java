package lk.ijse.drras.mapper.person;

import lk.ijse.drras.dto.person.donor.DonorCreateDTO;
import lk.ijse.drras.dto.person.donor.DonorUpdateDTO;
import lk.ijse.drras.dto.person.donor.DonorInternalDTO;
import lk.ijse.drras.dto.person.donor.DonorResponseDTO;
import lk.ijse.drras.entity.person.Donor;
import lk.ijse.drras.entity.user.User;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DonorMapper {


    // RequestDTO >>>> Entity

    public Donor toEntity(DonorCreateDTO dto) {

        Donor donor = new Donor();

        donor.setId(dto.getId());
        donor.setName(dto.getName());
        donor.setEmail(dto.getEmail());
        donor.setPhone(dto.getPhone());
        donor.setAddress(dto.getAddress());
        donor.setOrganization(dto.getOrganization());

        if (dto.getUserId() != null) {
            User user = new User();
            user.setId(dto.getId());
            donor.setUser(user);
        }

        return donor;
    }



    // Entity >>>> ResponseDTO

    public DonorResponseDTO toResponse(Donor donor) {

        DonorResponseDTO dto = new DonorResponseDTO();

        dto.setId(donor.getId());
        dto.setName(donor.getName());
        dto.setEmail(donor.getEmail());
        dto.setPhone(donor.getPhone());
        dto.setAddress(donor.getAddress());
        dto.setOrganization(donor.getOrganization());

        if (donor.getUser() != null) {
            dto.setUserId(donor.getUser().getId());
        }

        if (donor.getDonations() != null) {
            dto.setDonationCount(donor.getDonations().size());
        } else {
            dto.setDonationCount(0);
        }

        dto.setCreatedAt(donor.getCreatedAt());
        dto.setUpdatedAt(donor.getUpdatedAt());

        return dto;
    }



    // Entity >>>> Internal DTO

    public DonorInternalDTO toDTO(Donor donor) {

        DonorInternalDTO dto = new DonorInternalDTO();

        dto.setId(donor.getId());
        dto.setName(donor.getName());
        dto.setEmail(donor.getEmail());
        dto.setPhone(donor.getPhone());
        dto.setAddress(donor.getAddress());
        dto.setOrganization(donor.getOrganization());

        if (donor.getUser() != null) {
            dto.setUserId(donor.getUser().getId());
        }

        return dto;
    }



    // UpdateDTO >>>> Entity

    public void updateEntity(Donor donor, DonorUpdateDTO dto) {

        if (dto.getName() != null) {
            donor.setName(dto.getName());
        }

        if (dto.getEmail() != null) {
            donor.setEmail(dto.getEmail());
        }

        if (dto.getPhone() != null) {
            donor.setPhone(dto.getPhone());
        }

        if (dto.getAddress() != null) {
            donor.setAddress(dto.getAddress());
        }

        if (dto.getOrganization() != null) {
            donor.setOrganization(dto.getOrganization());
        }

        if (dto.getUserId() != null) {
            User user = new User();
            user.setId(dto.getUserId());
            donor.setUser(user);
        }
    }



    // List<Entity> >>>> List<ResponseDTO>

    public List<DonorResponseDTO> toResponseList(List<Donor> donors) {
        return donors.stream()
                .map(this::toResponse)
                .toList();
    }

}