package lk.ijse.drras.controller.person;

import jakarta.validation.Valid;
import lk.ijse.drras.dto.person.DisasterResidencyDTO;
import lk.ijse.drras.dto.person.PersonDTO;
import lk.ijse.drras.dto.person.PersonMatchDTO;
import lk.ijse.drras.dto.person.ResidencyEventDTO;
import lk.ijse.drras.dto.person.VerificationEventDTO;
import lk.ijse.drras.dto.person.VerificationUpdateDTO;
import lk.ijse.drras.service.person.PersonService;
import lk.ijse.drras.util.APIResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/people")
@RequiredArgsConstructor
public class PersonController {

    private final PersonService personService;

    @GetMapping("/possible-matches")
    public ResponseEntity<APIResponse<List<PersonMatchDTO>>> findPossibleMatches(
            @RequestParam UUID disasterEventId,
            @RequestParam(required = false) String phone,
            @RequestParam(required = false) String name) {
        return ResponseEntity.ok(new APIResponse<>(
                HttpStatus.OK.value(),
                "Possible matches retrieved successfully",
                personService.findPossibleMatches(disasterEventId, phone, name)
        ));
    }

    @GetMapping("/{id}")
    public ResponseEntity<APIResponse<PersonDTO>> getPerson(@PathVariable UUID id) {
        return ResponseEntity.ok(new APIResponse<>(
                HttpStatus.OK.value(),
                "Person retrieved successfully",
                personService.getPerson(id)
        ));
    }

    @PutMapping("/{id}")
    public ResponseEntity<APIResponse<PersonDTO>> updatePerson(
            @PathVariable UUID id,
            @Valid @RequestBody PersonDTO dto) {
        return ResponseEntity.ok(new APIResponse<>(
                HttpStatus.OK.value(),
                "Person updated successfully",
                personService.updatePerson(id, dto)
        ));
    }

    @PostMapping("/{id}/verification")
    public ResponseEntity<APIResponse<VerificationEventDTO>> verifyIdentity(
            @PathVariable UUID id,
            @Valid @RequestBody VerificationUpdateDTO dto) {
        return ResponseEntity.ok(new APIResponse<>(
                HttpStatus.OK.value(),
                "Identity verification recorded successfully",
                personService.verifyIdentity(id, dto)
        ));
    }

    @GetMapping("/{id}/verification")
    public ResponseEntity<APIResponse<List<VerificationEventDTO>>> getIdentityHistory(@PathVariable UUID id) {
        return ResponseEntity.ok(new APIResponse<>(
                HttpStatus.OK.value(),
                "Identity verification history retrieved successfully",
                personService.getIdentityHistory(id)
        ));
    }

    @PostMapping("/{id}/residencies")
    public ResponseEntity<APIResponse<DisasterResidencyDTO>> recordResidency(
            @PathVariable UUID id,
            @Valid @RequestBody DisasterResidencyDTO dto) {
        return ResponseEntity.ok(new APIResponse<>(
                HttpStatus.OK.value(),
                "Disaster residency recorded successfully",
                personService.recordResidency(id, dto)
        ));
    }

    @GetMapping("/{id}/residencies/history")
    public ResponseEntity<APIResponse<List<ResidencyEventDTO>>> getResidencyHistory(@PathVariable UUID id) {
        return ResponseEntity.ok(new APIResponse<>(
                HttpStatus.OK.value(),
                "Disaster residency history retrieved successfully",
                personService.getResidencyHistory(id)
        ));
    }

    @GetMapping("/{id}/residencies")
    public ResponseEntity<APIResponse<List<DisasterResidencyDTO>>> getResidencies(@PathVariable UUID id) {
        return ResponseEntity.ok(new APIResponse<>(
                HttpStatus.OK.value(),
                "Disaster residencies retrieved successfully",
                personService.getResidencies(id)
        ));
    }
}
