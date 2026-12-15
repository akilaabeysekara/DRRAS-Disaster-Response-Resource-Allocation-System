package lk.ijse.drras.dto.donation;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lk.ijse.drras.enums.donation.CurrencyType;
import lombok.Getter;
import lombok.Setter;

/**
 * Card details exist only for this request. They are not stored.
 */
@Getter
@Setter
public class CardDonationRequest {

    @NotNull(message = "Amount is required")
    @Positive(message = "Amount must be greater than zero")
    private Double amount;

    @NotNull(message = "Currency is required")
    private CurrencyType currency;

    @NotBlank(message = "Cardholder name is required")
    @Size(max = 100)
    private String cardholderName;

    @NotBlank(message = "Card number is required")
    @Size(max = 23)
    private String cardNumber;

    @Min(value = 1, message = "Expiry month is not valid")
    @Max(value = 12, message = "Expiry month is not valid")
    private int expiryMonth;

    @Min(value = 2024, message = "Expiry year is not valid")
    @Max(value = 2100, message = "Expiry year is not valid")
    private int expiryYear;

    @NotBlank(message = "Security code is required")
    @Size(min = 3, max = 4)
    private String cvv;

    @Override
    public String toString() {
        return "CardDonationRequest{amount=" + amount + ", currency=" + currency + ", card=redacted}";
    }
}
