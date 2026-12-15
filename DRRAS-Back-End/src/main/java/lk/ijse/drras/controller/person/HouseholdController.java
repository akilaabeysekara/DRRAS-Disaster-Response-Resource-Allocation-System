package lk.ijse.drras.controller.person;

import jakarta.validation.Valid;
import lk.ijse.drras.dto.person.CloseMembershipDTO;
import lk.ijse.drras.dto.person.HouseholdDTO;
import lk.ijse.drras.dto.person.HouseholdMemberDTO;
import lk.ijse.drras.dto.person.VerificationEventDTO;
import lk.ijse.drras.dto.person.VerificationUpdateDTO;
import lk.ijse.drras.service.person.HouseholdService;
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
@RequestMapping("/api/v1/households")
@RequiredArgsConstructor
public class HouseholdController {

    private final HouseholdService householdService;

    @PostMapping
    public ResponseEntity<APIResponse<HouseholdDTO>> createHousehold(@Valid @RequestBody HouseholdDTO dto) {
        return ResponseEntity.ok(new APIResponse<>(
                HttpStatus.OK.value(),
                "Household created successfully",
                householdService.createHousehold(dto)
        ));
    }

    @GetMapping("/{id}")
    public ResponseEntity<APIResponse<HouseholdDTO>> getHousehold(@PathVariable UUID id) {
        return ResponseEntity.ok(new APIResponse<>(
                HttpStatus.OK.value(),
                "Household retrieved successfully",
                householdService.getHousehold(id)
        ));
    }

    @PostMapping("/{id}/members")
    public ResponseEntity<APIResponse<HouseholdMemberDTO>> addMember(
            @PathVariable UUID id,
            @Valid @RequestBody HouseholdMemberDTO dto) {
        return ResponseEntity.ok(new APIResponse<>(
                HttpStatus.OK.value(),
                "Household member added successfully",
                householdService.addMember(id, dto)
        ));
    }

    @PostMapping("/{id}/members/{memberId}/close")
    public ResponseEntity<APIResponse<HouseholdMemberDTO>> closeMembership(
            @PathVariable UUID id,
            @PathVariable UUID memberId,
            @Valid @RequestBody CloseMembershipDTO dto) {
        return ResponseEntity.ok(new APIResponse<>(
                HttpStatus.OK.value(),
                "Household membership closed successfully",
                householdService.closeMembership(id, memberId, dto)
        ));
    }

    @GetMapping("/{id}/members")
    public ResponseEntity<APIResponse<List<HouseholdMemberDTO>>> getMembers(@PathVariable UUID id) {
        return ResponseEntity.ok(new APIResponse<>(
                HttpStatus.OK.value(),
                "Household members retrieved successfully",
                householdService.getMembers(id)
        ));
    }

    @PostMapping("/{id}/verification")
    public ResponseEntity<APIResponse<VerificationEventDTO>> verifyComposition(
            @PathVariable UUID id,
            @Valid @RequestBody VerificationUpdateDTO dto) {
        return ResponseEntity.ok(new APIResponse<>(
                HttpStatus.OK.value(),
                "Household verification recorded successfully",
                householdService.verifyComposition(id, dto)
        ));
    }

    @GetMapping("/{id}/verification")
    public ResponseEntity<APIResponse<List<VerificationEventDTO>>> getCompositionHistory(@PathVariable UUID id) {
        return ResponseEntity.ok(new APIResponse<>(
                HttpStatus.OK.value(),
                "Household verification history retrieved successfully",
                householdService.getCompositionHistory(id)
        ));
    }
}
