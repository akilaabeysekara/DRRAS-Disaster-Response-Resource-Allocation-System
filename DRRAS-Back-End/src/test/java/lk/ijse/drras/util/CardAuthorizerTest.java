package lk.ijse.drras.util;

import lk.ijse.drras.exception.CustomException;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CardAuthorizerTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 12, 7);

    @Test
    void approvesVisaAndKeepsOnlyTheLastFour() {
        CardAuthorizer.AuthorizedCard card = CardAuthorizer.authorize(
                "4242 4242 4242 4242", 12, 2028, "123", TODAY);

        assertThat(card.brand()).isEqualTo("VISA");
        assertThat(card.last4()).isEqualTo("4242");
    }

    @Test
    void approvesAmexWithAFourDigitCode() {
        CardAuthorizer.AuthorizedCard card = CardAuthorizer.authorize(
                "378282246310005", 1, 2027, "1234", TODAY);

        assertThat(card.brand()).isEqualTo("AMEX");
        assertThat(card.last4()).isEqualTo("0005");
    }

    @Test
    void approvesTheOtherAcceptedNetworks() {
        assertThat(CardAuthorizer.authorize("5555555555554444", 12, 2028, "123", TODAY).brand())
                .isEqualTo("MASTERCARD");
        assertThat(CardAuthorizer.authorize("6200000000000005", 12, 2028, "123", TODAY).brand())
                .isEqualTo("UNIONPAY");
        assertThat(CardAuthorizer.authorize("3530111333300000", 12, 2028, "123", TODAY).brand())
                .isEqualTo("JCB");
    }

    @Test
    void rejectsACardThatIsNotAccepted() {
        assertThatThrownBy(() -> CardAuthorizer.authorize("6011111111111117", 12, 2028, "123", TODAY))
                .isInstanceOf(CustomException.class)
                .hasMessage("This card is not accepted");
    }

    @Test
    void rejectsADeclinedTestCard() {
        assertThatThrownBy(() -> CardAuthorizer.authorize("4000000000000002", 12, 2028, "123", TODAY))
                .isInstanceOf(CustomException.class)
                .hasMessage("The card was declined");
    }

    @Test
    void rejectsAnExpiredCardAndABadSecurityCode() {
        assertThatThrownBy(() -> CardAuthorizer.authorize("4242424242424242", 11, 2026, "123", TODAY))
                .isInstanceOf(CustomException.class)
                .hasMessage("Card has expired");
        assertThatThrownBy(() -> CardAuthorizer.authorize("4242424242424242", 12, 2028, "12", TODAY))
                .isInstanceOf(CustomException.class)
                .hasMessage("Security code is not valid");
    }
}
