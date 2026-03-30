package lk.ijse.drras.dto.rescue.victimrequest;

import jakarta.validation.constraints.*;

import lk.ijse.drras.enums.disaster.EmergencyType;
import lk.ijse.drras.enums.rescue.VictimCondition;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VictimRequestCreateDTO {

        @NotNull(message = "Emergency type is required")
        private EmergencyType emergencyType;

        @NotBlank(message = "Description cannot be empty")
        @Size(max = 500, message = "Description cannot exceed 500 characters")
        private String description;

        @NotNull(message = "Number of people is required")
        @Min(value = 1, message = "Number of people must be at least 1")
        @Max(value = 1000, message = "Number of people is too large")
        private Integer numberOfPeople;

        @NotNull(message = "Victim condition is required")
        private VictimCondition victimCondition;

        @NotBlank(message = "Contact name is required")
        @Size(min = 2, max = 100, message = "Contact name must be between 2 and 100 characters")
        private String contactName;

        @NotBlank(message = "Contact number is required")
        @Pattern(
                regexp = "^(070|071|072|074|075|076|077|078|091)[0-9]{7}$",
                message = "Include valid Sri Lankan phone number"
        )
        private String contactNumber;

        // Optional – emergency reports may come from anyone
        private String recipientId;
        private String rescueTeamId;
        private String disasterEventId;
        private String geoLocationId;
        private String disasterZoneId;

        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
    }