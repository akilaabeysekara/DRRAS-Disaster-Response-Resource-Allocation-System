package lk.ijse.drras.util;

import lk.ijse.drras.enums.donation.PaymentStatus;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Locale;

import static org.assertj.core.api.Assertions.assertThat;

class PayHereSignaturesTest {

    private static final String MERCHANT_ID = "1211149";
    private static final String SECRET = "payhere-test-secret";

    @Test
    void checkoutHashMatchesThePayHereFormula() {
        assertThat(PayHereSignatures.checkoutHash(MERCHANT_ID, "DRRASORDER1", "1000.00", "LKR", SECRET))
                .isEqualTo("1779D77FE706955DA50208B843DDC426");
        assertThat(PayHereSignatures.checkoutHash(MERCHANT_ID, "Order12345", "2500.50", "USD", SECRET))
                .isEqualTo("CF7AB319EC1244B67157F957EDF49DC8");
    }

    @Test
    void notificationHashMatchesThePayHereFormula() {
        assertThat(PayHereSignatures.notificationHash(MERCHANT_ID, "DRRASORDER1", "1000.00", "LKR", "2", SECRET))
                .isEqualTo("FA833329DDA85EC012B1AC4852FCDDA7");
        assertThat(PayHereSignatures.notificationHash(MERCHANT_ID, "Order12345", "2500.50", "USD", "-1", SECRET))
                .isEqualTo("83E886D8BF16DDC2634BDAC0F09DDD0B");
    }

    @Test
    void amountUsesTwoDecimalPlacesInAFixedLocale() {
        Locale previous = Locale.getDefault();
        Locale.setDefault(Locale.GERMANY);
        try {
            assertThat(PayHereSignatures.formatAmount(new BigDecimal("1000"))).isEqualTo("1000.00");
            assertThat(PayHereSignatures.formatAmount(new BigDecimal("2500.5"))).isEqualTo("2500.50");
            assertThat(PayHereSignatures.formatAmount(new BigDecimal("10.1"))).isEqualTo("10.10");
        } finally {
            Locale.setDefault(previous);
        }
    }

    @Test
    void checksumComparisonAcceptsTheSameValueAndRejectsADifferentOne() {
        assertThat(PayHereSignatures.matches("FA833329DDA85EC012B1AC4852FCDDA7", "fa833329dda85ec012b1ac4852fcdda7"))
                .isTrue();
        assertThat(PayHereSignatures.matches("FA833329DDA85EC012B1AC4852FCDDA7", "AA"))
                .isFalse();
        assertThat(PayHereSignatures.matches("FA833329DDA85EC012B1AC4852FCDDA7", null))
                .isFalse();
        assertThat(PayHereSignatures.matches(null, "FA833329DDA85EC012B1AC4852FCDDA7"))
                .isFalse();
    }

    @Test
    void statusCodesMapToPaymentStates() {
        assertThat(PayHereStatuses.fromCode("2")).isEqualTo(PaymentStatus.SUCCESS);
        assertThat(PayHereStatuses.fromCode("0")).isEqualTo(PaymentStatus.PENDING);
        assertThat(PayHereStatuses.fromCode("-1")).isEqualTo(PaymentStatus.CANCELLED);
        assertThat(PayHereStatuses.fromCode("-2")).isEqualTo(PaymentStatus.FAILED);
        assertThat(PayHereStatuses.fromCode("-3")).isEqualTo(PaymentStatus.CHARGEDBACK);
        assertThat(PayHereStatuses.fromCode("9")).isNull();
        assertThat(PaymentStatus.PENDING.canMoveTo(PaymentStatus.SUCCESS)).isTrue();
        assertThat(PaymentStatus.SUCCESS.canMoveTo(PaymentStatus.FAILED)).isFalse();
        assertThat(PaymentStatus.SUCCESS.canMoveTo(PaymentStatus.CHARGEDBACK)).isTrue();
        assertThat(PaymentStatus.FAILED.countsAsReceivedFunds()).isFalse();
        assertThat(PaymentStatus.SUCCESS.countsAsReceivedFunds()).isTrue();
        assertThat(PaymentStatus.RECORDED.countsAsReceivedFunds()).isTrue();
    }

    @Test
    void cardDetailsKeepOnlyTheLastFourDigitsAndAKnownBrand() {
        assertThat(PayHereCardDetails.last4("4242424242424242")).isEqualTo("4242");
        assertThat(PayHereCardDetails.last4("************4242")).isEqualTo("4242");
        assertThat(PayHereCardDetails.last4("4242")).isEqualTo("4242");
        assertThat(PayHereCardDetails.last4("12")).isNull();
        assertThat(PayHereCardDetails.last4(null)).isNull();
        assertThat(PayHereCardDetails.brand("VISA")).isEqualTo("VISA");
        assertThat(PayHereCardDetails.brand("MASTER")).isEqualTo("MASTERCARD");
        assertThat(PayHereCardDetails.brand("AMEX")).isEqualTo("AMEX");
        assertThat(PayHereCardDetails.brand("UNIONPAY")).isNull();
        assertThat(PayHereCardDetails.brand("JCB")).isNull();
        assertThat(PayHereCardDetails.brand("EZCASH")).isNull();
    }
}
