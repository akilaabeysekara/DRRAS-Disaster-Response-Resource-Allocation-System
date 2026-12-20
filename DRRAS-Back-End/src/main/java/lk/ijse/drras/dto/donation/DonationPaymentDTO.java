package lk.ijse.drras.dto.donation;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.*;
import lk.ijse.drras.enums.donation.CurrencyType;
import lk.ijse.drras.enums.donation.PaymentMethod;
import lk.ijse.drras.enums.donation.PaymentStatus;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class DonationPaymentDTO {

    private String id;

    @NotNull(message = "Amount is required")
    @Positive(message = "Amount must be greater than zero")
    private Double amount;

    @NotNull(message = "Currency is required")
    private CurrencyType currency;

    @NotNull(message = "Payment method is required")
    private PaymentMethod paymentMethod;

    private PaymentStatus status;

    private String gatewayPaymentId;

    @NotBlank(message = "Transaction reference is required")
    @Size(max = 100)
    private String transactionReference;

    @NotNull(message = "Donation ID is required")
    private String donationId;

    private String cardBrand;
    private String cardLast4;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String receiptEmail;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}