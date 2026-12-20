package lk.ijse.drras.dto.donation;

import lk.ijse.drras.enums.donation.CurrencyType;
import lk.ijse.drras.enums.donation.DonationStatus;
import lk.ijse.drras.enums.donation.PaymentStatus;
import lombok.Getter;
import lombok.Setter;

/**
 * Payment state read from DRRAS after PayHere sends the browser back.
 * Redirect query parameters are not a source for these values.
 */
@Getter
@Setter
public class CardPaymentStatus {

    private String orderId;
    private String donationId;
    private String paymentId;
    private PaymentStatus paymentStatus;
    private DonationStatus donationStatus;
    private Double amount;
    private CurrencyType currency;
    private String cardBrand;
    private String cardLast4;
    private String gatewayPaymentId;
}
