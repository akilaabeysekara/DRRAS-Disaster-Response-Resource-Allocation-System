package lk.ijse.drras.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * PayHere Checkout settings. The merchant secret is never written to a response or a log line.
 * Sandbox stays the default. Live checkout requires an explicit flag and the live URL.
 */
@Component
@ConfigurationProperties(prefix = "drras.payhere")
@Getter
@Setter
public class PayHereProperties {

    public static final String SANDBOX_CHECKOUT_URL = "https://sandbox.payhere.lk/pay/checkout";
    public static final String LIVE_CHECKOUT_URL = "https://www.payhere.lk/pay/checkout";

    private boolean sandbox = true;
    private boolean liveEnabled = false;
    private String merchantId = "";
    private String merchantSecret = "";
    private String checkoutUrl = SANDBOX_CHECKOUT_URL;
    private String notifyUrl = "";
    private String returnUrl = "";
    private String cancelUrl = "";

    public boolean isConfigured() {
        return hasText(merchantId) || hasText(merchantSecret);
    }

    private static boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
