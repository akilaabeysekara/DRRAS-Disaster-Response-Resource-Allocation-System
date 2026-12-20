package lk.ijse.drras.config;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PayHereConfigurationGuardTest {

    @Test
    void emptySandboxConfigurationDoesNotStartPayHere() {
        new PayHereConfigurationGuard(new PayHereProperties()).validate();
    }

    @Test
    void enabledSandboxAcceptsTheSandboxCheckoutUrlAndPublicHttpsCallbacks() {
        PayHereProperties properties = configured();
        new PayHereConfigurationGuard(properties).validate();
    }

    @Test
    void sandboxRejectsTheLiveCheckoutUrl() {
        PayHereProperties properties = configured();
        properties.setCheckoutUrl(PayHereProperties.LIVE_CHECKOUT_URL);

        assertThatThrownBy(() -> new PayHereConfigurationGuard(properties).validate())
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("sandbox")
                .hasMessageNotContaining(properties.getMerchantSecret());
    }

    @Test
    void liveCheckoutRequiresTheExplicitFlagAndTheLiveUrl() {
        PayHereProperties properties = configured();
        properties.setSandbox(false);

        assertThatThrownBy(() -> new PayHereConfigurationGuard(properties).validate())
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("PAYHERE_LIVE_ENABLED");

        properties.setLiveEnabled(true);
        assertThatThrownBy(() -> new PayHereConfigurationGuard(properties).validate())
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining(PayHereProperties.LIVE_CHECKOUT_URL);

        properties.setCheckoutUrl(PayHereProperties.LIVE_CHECKOUT_URL);
        new PayHereConfigurationGuard(properties).validate();
    }

    @Test
    void sandboxCannotAlsoEnableLivePayments() {
        PayHereProperties properties = configured();
        properties.setLiveEnabled(true);

        assertThatThrownBy(() -> new PayHereConfigurationGuard(properties).validate())
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("PAYHERE_LIVE_ENABLED");
    }

    @Test
    void callbacksMustBePublicHttps() {
        PayHereProperties properties = configured();
        properties.setNotifyUrl("http://akilaabeysekara.com/api/v1/donation-payments/payhere/notify");
        assertThatThrownBy(() -> new PayHereConfigurationGuard(properties).validate())
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("https");

        properties.setNotifyUrl("https://localhost/api/v1/donation-payments/payhere/notify");
        assertThatThrownBy(() -> new PayHereConfigurationGuard(properties).validate())
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("localhost");

        properties.setNotifyUrl("https://127.0.0.1/api/v1/donation-payments/payhere/notify");
        assertThatThrownBy(() -> new PayHereConfigurationGuard(properties).validate())
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("localhost");
    }

    @Test
    void enabledConfigurationRequiresBothCredentials() {
        PayHereProperties properties = configured();
        properties.setMerchantSecret("");

        assertThatThrownBy(() -> new PayHereConfigurationGuard(properties).validate())
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("PAYHERE_MERCHANT_ID")
                .hasMessageNotContaining("1211149");
    }

    private static PayHereProperties configured() {
        PayHereProperties properties = new PayHereProperties();
        properties.setSandbox(true);
        properties.setLiveEnabled(false);
        properties.setMerchantId("1211149");
        properties.setMerchantSecret("payhere-test-secret");
        properties.setCheckoutUrl(PayHereProperties.SANDBOX_CHECKOUT_URL);
        properties.setNotifyUrl("https://akilaabeysekara.com/api/v1/donation-payments/payhere/notify");
        properties.setReturnUrl("https://akilaabeysekara.com/donations/payment/return");
        properties.setCancelUrl("https://akilaabeysekara.com/donations/payment/cancel");
        assertThat(properties.getMerchantSecret()).isNotBlank();
        return properties;
    }
}
