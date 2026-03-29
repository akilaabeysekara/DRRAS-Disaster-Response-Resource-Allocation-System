package lk.ijse.drras.controller.person;

import lombok.RequiredArgsConstructor;
import lk.ijse.drras.dto.person.recipient.*;
import lk.ijse.drras.service.person.RecipientService;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/recipients")
@RequiredArgsConstructor
public class RecipientController {

    private final RecipientService recipientService;


    //Create recipient
    @PostMapping
    public RecipientResponseDTO create(@Valid @RequestBody RecipientCreateDTO dto) {
        return recipientService.createRecipient(dto);
    }


    //Update recipient
    @PutMapping("/{id}")
    public RecipientResponseDTO update(
            @PathVariable String id,
            @Valid @RequestBody RecipientUpdateDTO dto) {

        return recipientService.updateRecipient(id, dto);
    }


    //Get recipient by id
    @GetMapping("/{id}")
    public RecipientResponseDTO getById(@PathVariable String id) {
        return recipientService.getRecipientById(id);
    }


    //Get all recipients
    @GetMapping
    public List<RecipientResponseDTO> getAll() {
        return recipientService.getAllRecipients();
    }


    //Delete recipient
    @DeleteMapping("/{id}")
    public void delete(@PathVariable String id) {
        recipientService.deleteRecipient(id);
    }
}