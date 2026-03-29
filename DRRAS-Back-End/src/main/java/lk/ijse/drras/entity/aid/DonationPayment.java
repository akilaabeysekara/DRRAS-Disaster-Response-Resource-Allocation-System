package lk.ijse.drras.entity.aid;

import jakarta.persistence.*;
import lk.ijse.drras.entity.base.BaseEntity;
import lk.ijse.drras.enums.aid.CurrencyType;
import lk.ijse.drras.enums.aid.PaymentMethod;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class DonationPayment extends BaseEntity {

    @Id
    private String id;

    // amount donor actually paid
    private Double originalAmount;

    // donor currency
    @Enumerated(EnumType.STRING)
    private CurrencyType currency;

    // exchange rate used (USD->LKR)
    private Double exchangeRate;

    // converted value stored in system
    private Double amountLkr;

    @Enumerated(EnumType.STRING)
    private PaymentMethod paymentMethod;

    private String transactionReference;

    @ManyToOne(fetch = FetchType.LAZY)
    private Donation donation;
}