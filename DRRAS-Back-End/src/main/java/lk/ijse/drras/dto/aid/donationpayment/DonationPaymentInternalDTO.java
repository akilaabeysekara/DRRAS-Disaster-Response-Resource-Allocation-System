package lk.ijse.drras.dto.aid.donationpayment;

import lk.ijse.drras.enums.aid.CurrencyType;
import lk.ijse.drras.enums.aid.PaymentMethod;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DonationPaymentInternalDTO {

    private String id;

    private Double originalAmount;

    private CurrencyType currency;

    private Double exchangeRate;

    private Double amountLkr;

    private PaymentMethod paymentMethod;

    private String transactionReference;

    private String donationId;
}