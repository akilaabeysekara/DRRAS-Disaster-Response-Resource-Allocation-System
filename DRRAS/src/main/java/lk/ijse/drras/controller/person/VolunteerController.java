package lk.ijse.drras.controller.person;

import jakarta.validation.Valid;
import lk.ijse.drras.dto.person.volunteer.*;
import lk.ijse.drras.service.person.VolunteerService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/volunteers")
@RequiredArgsConstructor
public class VolunteerController {

    private final VolunteerService volunteerService;


    //Create volunteer
    @PostMapping
    public VolunteerResponseDTO createVolunteer(@Valid @RequestBody VolunteerCreateDTO dto) {
        return volunteerService.createVolunteer(dto);
    }


    //Update volunteer
    @PutMapping("/{id}")
    public VolunteerResponseDTO updateVolunteer(
            @PathVariable String id,
            @Valid @RequestBody VolunteerUpdateDTO dto
    ) {
        return volunteerService.updateVolunteer(id, dto);
    }


    //Get volunteer by id
    @GetMapping("/{id}")
    public VolunteerResponseDTO getVolunteer(@PathVariable String id) {
        return volunteerService.getVolunteer(id);
    }


    //Get all volunteers
    @GetMapping
    public List<VolunteerResponseDTO> getAllVolunteers() {
        return volunteerService.getAllVolunteers();
    }


    //Delete volunteer
    @DeleteMapping("/{id}")
    public void deleteVolunteer(@PathVariable String id) {
        volunteerService.deleteVolunteer(id);
    }

}