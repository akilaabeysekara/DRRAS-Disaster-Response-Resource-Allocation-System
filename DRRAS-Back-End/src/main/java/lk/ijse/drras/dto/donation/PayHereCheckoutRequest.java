package lk.ijse.drras.dto.donation;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lk.ijse.drras.enums.donation.CurrencyType;
import lombok.Getter;
import lombok.Setter;

/**
 * Starts a PayHere hosted checkout. Card number, expiry, and security code are not fields.
 * Unknown properties are rejected so a card payload cannot be accepted by mistake.
 */
@Getter
@Setter
@JsonIgnoreProperties(ignoreUnknown = false)
public class PayHereCheckoutRequest {

    @NotNull(message = "Amount is required")
    @Positive(message = "Amount must be greater than zero")
    private Double amount;

    @NotNull(message = "Currency is required")
    private CurrencyType currency;

    @NotBlank(message = "Address is required")
    @Size(max = 200)
    private String address;

    @NotBlank(message = "City is required")
    @Size(max = 50)
    private String city;

    @NotBlank(message = "Country is required")
    @Size(max = 50)
    private String country;

    /**
     * Used only when the donor record does not already contain a first and last name.
     */
    @Size(max = 50)
    private String firstName;

    @Size(max = 50)
    private String lastName;
}
