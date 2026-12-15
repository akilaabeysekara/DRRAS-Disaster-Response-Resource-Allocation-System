package lk.ijse.drras.controller.victim;

import jakarta.validation.Valid;
import lk.ijse.drras.dto.victim.LinkPersonDTO;
import lk.ijse.drras.dto.person.PersonDTO;
import lk.ijse.drras.service.person.PersonService;
import lk.ijse.drras.util.APIResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/victim-requests")
@RequiredArgsConstructor
public class RequestPersonController {

    private final PersonService personService;

    @PostMapping("/{id}/people")
    public ResponseEntity<APIResponse<PersonDTO>> addPerson(
            @PathVariable UUID id,
            @Valid @RequestBody PersonDTO dto) {
        return ResponseEntity.ok(new APIResponse<>(
                HttpStatus.OK.value(),
                "Person registered on the victim request",
                personService.addToRequest(id, dto)
        ));
    }

    @PostMapping("/{id}/link-person")
    public ResponseEntity<APIResponse<PersonDTO>> linkPerson(
            @PathVariable UUID id,
            @Valid @RequestBody LinkPersonDTO dto) {
        return ResponseEntity.ok(new APIResponse<>(
                HttpStatus.OK.value(),
                "Person linked to the victim request",
                personService.linkToRequest(id, dto)
        ));
    }

    @GetMapping("/{id}/people")
    public ResponseEntity<APIResponse<List<PersonDTO>>> getPeople(@PathVariable UUID id) {
        return ResponseEntity.ok(new APIResponse<>(
                HttpStatus.OK.value(),
                "People on the victim request retrieved successfully",
                personService.getPeopleForRequest(id)
        ));
    }
}
