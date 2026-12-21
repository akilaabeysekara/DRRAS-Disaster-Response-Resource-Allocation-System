package lk.ijse.drras.util;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class PayHereCallbackUrlsTest {

    private static final String CONFIGURED = "https://drras.akilaabeysekara.com/donations/payment/return";
    private static final List<String> ALLOWED = List.of(
            "https://drras.akilaabeysekara.com",
            "https://drras-frontend.vercel.app");

    @Test
    void allowedHttpsOriginKeepsTheConfiguredPath() {
        assertThat(PayHereCallbackUrls.forBrowserOrigin(
                CONFIGURED, "https://drras-frontend.vercel.app", ALLOWED))
                .isEqualTo("https://drras-frontend.vercel.app/donations/payment/return");
        assertThat(PayHereCallbackUrls.forBrowserOrigin(
                CONFIGURED, "https://drras.akilaabeysekara.com", ALLOWED))
                .isEqualTo(CONFIGURED);
    }

    @Test
    void unknownOrUnsafeOriginsKeepTheConfiguredUrl() {
        assertThat(PayHereCallbackUrls.forBrowserOrigin(CONFIGURED, "https://evil.example", ALLOWED))
                .isEqualTo(CONFIGURED);
        assertThat(PayHereCallbackUrls.forBrowserOrigin(CONFIGURED, "http://drras.akilaabeysekara.com", ALLOWED))
                .isEqualTo(CONFIGURED);
        assertThat(PayHereCallbackUrls.forBrowserOrigin(CONFIGURED, null, ALLOWED))
                .isEqualTo(CONFIGURED);
        assertThat(PayHereCallbackUrls.forBrowserOrigin(CONFIGURED, "https://drras-frontend.vercel.app", List.of()))
                .isEqualTo(CONFIGURED);
        assertThat(PayHereCallbackUrls.forBrowserOrigin(
                CONFIGURED,
                "https://drras-frontend.vercel.app",
                List.of("https://drras.akilaabeysekara.com,https://drras-frontend.vercel.app")))
                .isEqualTo("https://drras-frontend.vercel.app/donations/payment/return");
    }
}
