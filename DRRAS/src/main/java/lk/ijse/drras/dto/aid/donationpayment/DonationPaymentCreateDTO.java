package lk.ijse.drras.dto.aid.donationpayment;

import jakarta.validation.constraints.*;
import lk.ijse.drras.enums.aid.CurrencyType;
import lk.ijse.drras.enums.aid.PaymentMethod;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DonationPaymentCreateDTO {

    @NotNull(message = "Original amount is required")
    @Positive(message = "Original amount must be greater than 0")
    private Double originalAmount;

    @NotNull(message = "Currency type is required")
    private CurrencyType currency;

    @NotNull(message = "Exchange rate is required")
    @Positive(message = "Exchange rate must be greater than 0")
    private Double exchangeRate;

    @NotNull(message = "Amount in LKR is required")
    @Positive(message = "Amount in LKR must be greater than 0")
    private Double amountLkr;

    @NotNull(message = "Payment method is required")
    private PaymentMethod paymentMethod;

    @NotBlank(message = "Transaction reference is required")
    @Size(max = 100, message = "Transaction reference cannot exceed 100 characters")
    private String transactionReference;

    @NotBlank(message = "Donation ID is required")
    private String donationId;
}