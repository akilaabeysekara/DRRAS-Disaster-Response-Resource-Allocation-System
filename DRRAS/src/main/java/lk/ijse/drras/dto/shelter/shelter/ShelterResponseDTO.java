package lk.ijse.drras.dto.shelter.shelter;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ShelterResponseDTO {

    private String id;

    private String shelterName;

    private Integer capacity;

    private Integer currentOccupancy;

    private String contactNumber;

    private Boolean active;

    private String evacuationPlanId;

    private String locationId;

    private String reliefCenterId;

     private int residentCount;
     private int rescueRecordCount;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}