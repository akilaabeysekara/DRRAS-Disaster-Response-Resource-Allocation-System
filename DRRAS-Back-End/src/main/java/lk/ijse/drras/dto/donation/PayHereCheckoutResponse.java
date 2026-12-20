package lk.ijse.drras.dto.donation;

import lk.ijse.drras.enums.donation.DonationStatus;
import lk.ijse.drras.enums.donation.PaymentStatus;
import lombok.Getter;
import lombok.Setter;

import java.util.Map;

/**
 * Values the browser posts to PayHere Checkout. The merchant secret is not a field.
 */
@Getter
@Setter
public class PayHereCheckoutResponse {

    private String checkoutUrl;
    private String orderId;
    private String donationId;
    private String paymentId;
    private DonationStatus donationStatus;
    private PaymentStatus paymentStatus;
    private Map<String, String> fields;
}
