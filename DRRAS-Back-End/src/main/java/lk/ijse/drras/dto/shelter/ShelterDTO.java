package lk.ijse.drras.dto.shelter;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lk.ijse.drras.enums.shelter.ShelterStatus;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ShelterDTO {

    private String id;

    @NotBlank(message = "Shelter name is required")
    @Size(max = 100, message = "Name must not exceed 100 characters")
    private String name;

    @NotNull(message = "Capacity is required")
    @PositiveOrZero(message = "Capacity must be zero or positive")
    private Integer capacity;

    @PositiveOrZero(message = "Current occupancy must be zero or positive")
    private Integer currentOccupancy;

    private Integer availableCapacity;

    @NotBlank(message = "Contact number is required")
    @Pattern(regexp = "^\\+?[0-9]{10}$", message = "Invalid phone number format")
    private String contactNumber;

    @Size(max = 500, message = "Facilities must not exceed 500 characters")
    private String facilities;

    private ShelterStatus status;

    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private Double latitude;

    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private Double longitude;

    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String address;

    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String district;

    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String province;

    @NotNull(message = "Location is required")
    private String locationId;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
