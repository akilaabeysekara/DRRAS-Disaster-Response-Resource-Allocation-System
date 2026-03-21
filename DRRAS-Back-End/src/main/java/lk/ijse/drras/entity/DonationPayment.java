package lk.ijse.drras.entity;

import jakarta.persistence.*;
import lk.ijse.drras.enums.PaymentMethod;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class DonationPayment extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Double amount;

    @Enumerated(EnumType.STRING)
    private PaymentMethod paymentMethod;

    private String transactionReference;

    @ManyToOne(fetch = FetchType.LAZY)
    private Donation donation;
}