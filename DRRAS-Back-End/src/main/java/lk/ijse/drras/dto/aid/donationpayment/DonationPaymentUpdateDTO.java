package lk.ijse.drras.dto.aid.donationpayment;

import jakarta.validation.constraints.*;
import lk.ijse.drras.enums.aid.CurrencyType;
import lk.ijse.drras.enums.aid.PaymentMethod;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DonationPaymentUpdateDTO {

    @Positive(message = "Original amount must be greater than 0")
    private Double originalAmount;

    private CurrencyType currency;

    @Positive(message = "Exchange rate must be greater than 0")
    private Double exchangeRate;

    @Positive(message = "Amount in LKR must be greater than 0")
    private Double amountLkr;

    private PaymentMethod paymentMethod;

    @Size(max = 100, message = "Transaction reference cannot exceed 100 characters")
    private String transactionReference;
}