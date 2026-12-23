package lk.ijse.drras.entity.donation;
import lk.ijse.drras.entity.BaseEntity;


import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lk.ijse.drras.enums.donation.CurrencyType;
import lk.ijse.drras.enums.donation.PaymentMethod;
import lk.ijse.drras.enums.donation.PaymentStatus;
import lk.ijse.drras.enums.donation.ReceiptEmailStatus;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Getter
@Setter
public class DonationPayment extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(nullable = false, unique = true, updatable = false)
    private UUID id;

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

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "payment_status", nullable = false, length = 20)
    private PaymentStatus status;

    @NotBlank
    @Column(nullable = false, unique = true, length = 100)
    private String transactionReference;

    @Column(name = "gateway_payment_id", unique = true, length = 100)
    private String gatewayPaymentId;

    @Column(name = "gateway_status_code", length = 8)
    private String gatewayStatusCode;

    @Column(length = 20)
    private String cardBrand;

    @Column(length = 4)
    private String cardLast4;

    @Enumerated(EnumType.STRING)
    @Column(name = "receipt_email_status", length = 20)
    private ReceiptEmailStatus receiptEmailStatus;

    @Column(name = "receipt_email_sent_at")
    private LocalDateTime receiptEmailSentAt;

    @NotNull
    @ManyToOne
    @JoinColumn(nullable = false)
    private Donation donation;
}