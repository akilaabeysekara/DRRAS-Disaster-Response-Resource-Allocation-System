package lk.ijse.drras.dto.shelter.shelterresident;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class ShelterResidentResponseDTO {

    private String id;

    private LocalDateTime checkInTime;

    private LocalDateTime checkOutTime;

    private String shelterId;

    private String recipientId;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}