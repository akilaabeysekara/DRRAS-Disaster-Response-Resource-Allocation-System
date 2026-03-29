package lk.ijse.drras.service.person.impl;

import jakarta.persistence.EntityNotFoundException;
import lk.ijse.drras.dto.person.volunteer.*;
import lk.ijse.drras.entity.person.Volunteer;
import lk.ijse.drras.mapper.person.VolunteerMapper;
import lk.ijse.drras.repository.person.VolunteerRepository;
import lk.ijse.drras.service.person.VolunteerService;
import lk.ijse.drras.util.IdGenerator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class VolunteerServiceImpl implements VolunteerService {

    private final VolunteerRepository volunteerRepository;
    private final VolunteerMapper volunteerMapper;
    private final IdGenerator idGenerator;


    //Create volunteer
    @Override
    public VolunteerResponseDTO createVolunteer(VolunteerCreateDTO dto) {

        Volunteer volunteer = volunteerMapper.toEntity(dto);

        //Generate ID
        volunteer.setId(idGenerator.generate("volunteer", "VOL"));

        Volunteer savedVolunteer = volunteerRepository.save(volunteer);

        return volunteerMapper.toResponseDTO(savedVolunteer);
    }


    //Update volunteer
    @Override
    public VolunteerResponseDTO updateVolunteer(String id, VolunteerUpdateDTO dto) {

        Volunteer volunteer = volunteerRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Volunteer not found"));

        //Update fields
        volunteerMapper.updateEntity(dto, volunteer);

        Volunteer updated = volunteerRepository.save(volunteer);

        return volunteerMapper.toResponseDTO(updated);
    }


    //Get volunteer by id
    @Override
    public VolunteerResponseDTO getVolunteer(String id) {

        Volunteer volunteer = volunteerRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Volunteer not found"));

        return volunteerMapper.toResponseDTO(volunteer);
    }


    //Get all volunteers
    @Override
    public List<VolunteerResponseDTO> getAllVolunteers() {

        List<Volunteer> volunteers = volunteerRepository.findAll();

        return volunteerMapper.toResponseDTOList(volunteers);
    }


    //Delete volunteer
    @Override
    public void deleteVolunteer(String id) {

        if (!volunteerRepository.existsById(id)) {
            throw new EntityNotFoundException("Volunteer not found");
        }

        volunteerRepository.deleteById(id);
    }

}