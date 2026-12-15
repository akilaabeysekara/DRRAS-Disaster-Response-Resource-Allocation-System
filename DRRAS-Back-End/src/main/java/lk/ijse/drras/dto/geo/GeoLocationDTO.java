package lk.ijse.drras.dto.geo;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class GeoLocationDTO {

    private String id;

    @NotNull(message = "Latitude is required")
    private Double latitude;

    @NotNull(message = "Longitude is required")
    private Double longitude;

    @NotBlank(message = "Address is required")
    @Size(max = 255, message = "Address must not exceed 255 characters")
    private String address;

    @NotBlank(message = "District is required")
    @Size(max = 100, message = "District must not exceed 100 characters")
    private String district;

    @NotBlank(message = "Province is required")
    @Size(max = 100, message = "Province must not exceed 100 characters")
    private String province;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    /** Present only on a catalogue update. Omitted from responses. */
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    @Size(max = 255, message = "Location change reason must not exceed 255 characters")
    private String reason;

    /** Administrator confirmation for an address change on a shared pin. */
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private Boolean confirmSharedUpdate;
}