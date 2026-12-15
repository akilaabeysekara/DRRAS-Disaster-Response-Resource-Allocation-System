package lk.ijse.drras.dto.victim;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lk.ijse.drras.enums.victim.AssistanceType;
import lk.ijse.drras.enums.disaster.EmergencyType;
import lk.ijse.drras.enums.geo.LocationAccuracy;
import lk.ijse.drras.enums.geo.LocationSource;
import lk.ijse.drras.enums.victim.VictimCondition;
import lombok.Data;

@Data
public class EmergencyRegistrationDTO {

    /** Absent when the victim is reporting a disaster that is not on file yet. */
    private String disasterEventId;

    /** Creates an unverified disaster from this report instead of using one already on file. */
    private Boolean registerNewDisaster;

    private String locationId;

    private Double latitude;

    private Double longitude;

    @Size(max = 255, message = "Address must not exceed 255 characters")
    private String address;

    @Size(max = 100, message = "District must not exceed 100 characters")
    private String district;

    @Size(max = 100, message = "Province must not exceed 100 characters")
    private String province;

    private LocationSource locationSource;

    @NotNull(message = "Location accuracy is required")
    private LocationAccuracy locationAccuracy;

    @NotNull(message = "Emergency type is required")
    private EmergencyType emergencyType;

    @NotNull(message = "Assistance type is required")
    private AssistanceType assistanceType;

    @NotNull(message = "Description is required")
    @Size(min = 1, message = "Description is required")
    private String description;

    @NotNull(message = "Number of people is required")
    @Positive(message = "Number of people must be positive")
    private Integer numberOfPeople;

    @NotNull(message = "Victim condition is required")
    private VictimCondition condition;

    @Size(max = 50, message = "Contact name must not exceed 50 characters")
    private String contactName;

    @Pattern(regexp = "^\\+?[0-9]{10}$", message = "Invalid phone number format")
    private String contactNumber;
}
