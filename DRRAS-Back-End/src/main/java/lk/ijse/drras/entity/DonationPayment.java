package lk.ijse.drras.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lk.ijse.drras.enums.CurrencyType;
import lk.ijse.drras.enums.PaymentMethod;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class DonationPayment extends BaseEntity {

    @Id
    @Column(nullable = false, unique = true)
    private String id;

    @NotNull
    @Positive
    @Column(nullable = false)
    private Double amount;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private CurrencyType currency;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private PaymentMethod paymentMethod;

    @NotBlank
    @Column(nullable = false, length = 100)
    private String transactionReference;

    @NotNull
    @ManyToOne
    @JoinColumn(nullable = false)
    private Donation donation;
}