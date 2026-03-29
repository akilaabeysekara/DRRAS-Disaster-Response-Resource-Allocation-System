package lk.ijse.drras.dto.aid.donationpayment;

import lk.ijse.drras.enums.aid.CurrencyType;
import lk.ijse.drras.enums.aid.PaymentMethod;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class DonationPaymentResponseDTO {

    private String id;

    private Double originalAmount;

    private CurrencyType currency;

    private Double exchangeRate;

    private Double amountLkr;

    private PaymentMethod paymentMethod;

    private String transactionReference;

    private String donationId;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}