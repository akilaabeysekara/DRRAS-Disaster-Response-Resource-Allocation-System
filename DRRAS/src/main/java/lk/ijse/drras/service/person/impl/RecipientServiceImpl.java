package lk.ijse.drras.service.person.impl;

import lombok.RequiredArgsConstructor;
import lk.ijse.drras.dto.person.recipient.*;
import lk.ijse.drras.entity.person.NationalRegistry;
import lk.ijse.drras.entity.person.Recipient;
import lk.ijse.drras.entity.user.User;
import lk.ijse.drras.mapper.person.RecipientMapper;
import lk.ijse.drras.repository.person.NationalRegistryRepository;
import lk.ijse.drras.repository.person.RecipientRepository;
import lk.ijse.drras.repository.user.UserRepository;
import lk.ijse.drras.service.person.RecipientService;
import lk.ijse.drras.util.IdGenerator;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RecipientServiceImpl implements RecipientService {

    private final RecipientRepository recipientRepository;
    private final NationalRegistryRepository nationalRegistryRepository;
    private final UserRepository userRepository;
    private final RecipientMapper mapper;
    private final IdGenerator idGenerator;


    //Create new recipient
    @Override
    public RecipientResponseDTO createRecipient(RecipientCreateDTO dto) {

        //Check citizen exists
        NationalRegistry citizen = nationalRegistryRepository.findById(dto.getCitizenId())
                .orElseThrow(() -> new RuntimeException("Citizen not found"));


        Recipient recipient = mapper.toEntity(dto);

        //Generate ID if needed
        if (recipient.getId() == null || recipient.getId().isBlank()) {
            recipient.setId(idGenerator.generate("recipient", "RCP"));
        }

        recipient.setCitizen(citizen);

        //Attach user if provided
        if (dto.getUserId() != null) {
            User user = userRepository.findById(dto.getUserId())
                    .orElseThrow(() -> new RuntimeException("User not found"));
            recipient.setUser(user);
        }

        recipientRepository.save(recipient);

        return mapper.toResponse(recipient);
    }


    //Update recipient
    @Override
    public RecipientResponseDTO updateRecipient(String id, RecipientUpdateDTO dto) {

        Recipient recipient = recipientRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Recipient not found"));

        mapper.updateEntity(recipient, dto);

        //Update citizen if provided
        if (dto.getCitizenId() != null) {
            NationalRegistry citizen = nationalRegistryRepository.findById(dto.getCitizenId())
                    .orElseThrow(() -> new RuntimeException("Citizen not found"));

            recipient.setCitizen(citizen);
        }

        //Update user if provided
        if (dto.getUserId() != null) {
            User user = userRepository.findById(dto.getUserId())
                    .orElseThrow(() -> new RuntimeException("User not found"));

            recipient.setUser(user);
        }

        recipientRepository.save(recipient);

        return mapper.toResponse(recipient);
    }


    //Get recipient by id
    @Override
    public RecipientResponseDTO getRecipientById(String id) {

        Recipient recipient = recipientRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Recipient not found"));

        return mapper.toResponse(recipient);
    }


    //Get all recipients
    @Override
    public List<RecipientResponseDTO> getAllRecipients() {

        return mapper.toResponseList(recipientRepository.findAll());
    }


    //Delete recipient
    @Override
    public void deleteRecipient(String id) {

        if (!recipientRepository.existsById(id)) {
            throw new RuntimeException("Recipient not found");
        }

        recipientRepository.deleteById(id);
    }
}