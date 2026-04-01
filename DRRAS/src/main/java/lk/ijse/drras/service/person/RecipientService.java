package lk.ijse.drras.service.person;

import lk.ijse.drras.dto.person.recipient.*;

import java.util.List;

public interface RecipientService {

    //Create recipient
    RecipientResponseDTO createRecipient(RecipientCreateDTO dto);

    //Update recipient
    RecipientResponseDTO updateRecipient(String id, RecipientUpdateDTO dto);

    //Get recipient by id
    RecipientResponseDTO getRecipientById(String id);

    //Get all recipients
    List<RecipientResponseDTO> getAllRecipients();

    //Delete recipient
    void deleteRecipient(String id);
}