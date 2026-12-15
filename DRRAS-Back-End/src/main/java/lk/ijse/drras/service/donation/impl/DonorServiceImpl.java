package lk.ijse.drras.service.donation.impl;

import lk.ijse.drras.dto.donation.DonorDTO;
import lk.ijse.drras.entity.donation.Donor;
import lk.ijse.drras.entity.user.User;
import lk.ijse.drras.enums.UserRole;
import lk.ijse.drras.exception.CustomException;
import lk.ijse.drras.exception.ResourceNotFoundException;
import lk.ijse.drras.repository.donation.DonorRepository;
import lk.ijse.drras.repository.user.UserRepository;
import lk.ijse.drras.service.donation.DonorService;
import lk.ijse.drras.service.donation.PublicDonorLink;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;
import java.util.UUID;
import lk.ijse.drras.util.PageResponse;
import org.springframework.data.domain.Pageable;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class DonorServiceImpl implements DonorService {

    private final DonorRepository donorRepository;
    private final UserRepository userRepository;
    private final ModelMapper modelMapper;
    private final PublicDonorLink publicDonorLink;

    //Create donor
    @Override
    @Transactional
    public DonorDTO createDonor(DonorDTO dto) {
        User actor = currentUser();
        if (actor != null && actor.getRole() == UserRole.PUBLIC) {
            return registerPublicDonor(actor, dto);
        }

        if (donorRepository.existsByEmail(dto.getEmail())) {
            throw new CustomException("Email already exists");
        }

        Donor donor = modelMapper.map(dto, Donor.class);


        Donor savedDonor = donorRepository.save(donor);

        return modelMapper.map(savedDonor, DonorDTO.class);
    }

    @Override
    @Transactional
    public DonorDTO currentDonor() {
        User actor = currentUser();
        if (actor == null) {
            throw new CustomException("Sign in is required");
        }
        if (actor.getRole() == UserRole.PUBLIC) {
            return modelMapper.map(publicDonorLink.ensure(actor), DonorDTO.class);
        }
        return donorRepository.findByUser_Id(actor.getId())
                .map(donor -> modelMapper.map(donor, DonorDTO.class))
                .orElseThrow(() -> new ResourceNotFoundException("This account is not a donor"));
    }

    //Update donor
    @Override
    public DonorDTO updateDonor(UUID id, DonorDTO dto) {

        Donor donor = donorRepository.findById(id)
                .orElseThrow(() -> new CustomException("Donor not found"));

        if (dto.getName() != null) {
            donor.setName(dto.getName());
        }

        if (dto.getEmail() != null && !dto.getEmail().equals(donor.getEmail())) {

            if (donorRepository.existsByEmail(dto.getEmail())) {
                throw new CustomException("Email already exists");
            }

            donor.setEmail(dto.getEmail());
        }

        if (dto.getPhone() != null) {
            donor.setPhone(dto.getPhone());
        }

        Donor updatedDonor = donorRepository.save(donor);

        return modelMapper.map(updatedDonor, DonorDTO.class);
    }

    //Get donor by ID
    @Override
    public DonorDTO getDonorById(UUID id) {

        Donor donor = donorRepository.findById(id)
                .orElseThrow(() -> new CustomException("Donor not found"));

        return modelMapper.map(donor, DonorDTO.class);
    }

    //Get all donors
    @Override
    public List<DonorDTO> getAllDonors() {

        return donorRepository.findAll()
                .stream()
                .map(donor -> modelMapper.map(donor, DonorDTO.class))
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<DonorDTO> pageDonors(Pageable pageable) {
        return PageResponse.of(donorRepository.findAll(pageable), donor -> modelMapper.map(donor, DonorDTO.class));
    }

    //Delete donor
    @Override
    public void deleteDonor(UUID id) {

        Donor donor = donorRepository.findById(id)
                .orElseThrow(() -> new CustomException("Donor not found"));

        donorRepository.delete(donor);
    }

    private DonorDTO registerPublicDonor(User actor, DonorDTO dto) {
        if (donorRepository.findByUser_Id(actor.getId()).isPresent()) {
            throw new CustomException("This account is already registered as a donor");
        }
        Donor donor = donorRepository.findByEmail(actor.getEmail()).orElseGet(Donor::new);
        if (donor.getUser() != null && !donor.getUser().getId().equals(actor.getId())) {
            throw new CustomException("Email already exists");
        }
        donor.setUser(actor);
        donor.setName(dto.getName());
        donor.setEmail(actor.getEmail());
        donor.setPhone(dto.getPhone());
        return modelMapper.map(donorRepository.save(donor), DonorDTO.class);
    }

    private User currentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication.getName() == null
                || authentication.getName().isBlank()
                || "anonymousUser".equals(authentication.getName())) {
            return null;
        }
        return userRepository.findByEmail(authentication.getName()).orElse(null);
    }
}