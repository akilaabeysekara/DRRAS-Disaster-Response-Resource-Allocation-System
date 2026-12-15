package lk.ijse.drras.dto.donation;

import com.fasterxml.jackson.annotation.JsonInclude;
import lk.ijse.drras.enums.donation.CurrencyType;
import lk.ijse.drras.enums.donation.DonationStatus;
import lombok.Data;

@Data
public class CardDonationReceipt {

    private String donationId;
    private String paymentId;
    private Double amount;
    private CurrencyType currency;
    private String cardBrand;
    private String cardLast4;
    private String transactionReference;
    private DonationStatus status;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String receiptEmail;
}
