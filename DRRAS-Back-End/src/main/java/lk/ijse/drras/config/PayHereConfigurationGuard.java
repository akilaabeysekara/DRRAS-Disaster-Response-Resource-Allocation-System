package lk.ijse.drras.config;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.util.Locale;

/**
 * Refuses to start when PayHere is switched on with a missing value, a localhost callback,
 * or a sandbox/live mismatch. An empty merchant id leaves the integration off.
 */
@Component
public class PayHereConfigurationGuard implements ApplicationRunner {

    private final PayHereProperties payHere;

    public PayHereConfigurationGuard(PayHereProperties payHere) {
        this.payHere = payHere;
    }

    @Override
    public void run(ApplicationArguments args) {
        validate();
    }

    public void validate() {
        boolean liveAttempt = !payHere.isSandbox() || payHere.isLiveEnabled();
        if (!payHere.isConfigured() && !liveAttempt) {
            return;
        }
        if (!hasText(payHere.getMerchantId()) || !hasText(payHere.getMerchantSecret())) {
            throw new IllegalStateException(
                    "PayHere is enabled but PAYHERE_MERCHANT_ID and PAYHERE_MERCHANT_SECRET are both required");
        }
        if (payHere.isSandbox() && payHere.isLiveEnabled()) {
            throw new IllegalStateException("PayHere sandbox mode cannot be combined with PAYHERE_LIVE_ENABLED");
        }
        String checkoutUrl = normalize(payHere.getCheckoutUrl());
        if (payHere.isSandbox()) {
            if (!PayHereProperties.SANDBOX_CHECKOUT_URL.equals(checkoutUrl)) {
                throw new IllegalStateException(
                        "PayHere sandbox mode requires checkout URL " + PayHereProperties.SANDBOX_CHECKOUT_URL);
            }
        } else if (!payHere.isLiveEnabled()) {
            throw new IllegalStateException("Live PayHere checkout requires PAYHERE_LIVE_ENABLED=true");
        } else if (!PayHereProperties.LIVE_CHECKOUT_URL.equals(checkoutUrl)) {
            throw new IllegalStateException(
                    "Live PayHere mode requires checkout URL " + PayHereProperties.LIVE_CHECKOUT_URL);
        }
        requirePublicHttps(payHere.getNotifyUrl(), "PAYHERE_NOTIFY_URL");
        requirePublicHttps(payHere.getReturnUrl(), "PAYHERE_RETURN_URL");
        requirePublicHttps(payHere.getCancelUrl(), "PAYHERE_CANCEL_URL");
    }

    private static void requirePublicHttps(String value, String name) {
        if (!hasText(value)) {
            throw new IllegalStateException(name + " is required when PayHere is enabled");
        }
        URI uri;
        try {
            uri = URI.create(value.trim());
        } catch (IllegalArgumentException exception) {
            throw new IllegalStateException(name + " must be an https URL");
        }
        if (!"https".equalsIgnoreCase(uri.getScheme()) || hasText(uri.getUserInfo())) {
            throw new IllegalStateException(name + " must be an https URL");
        }
        String host = uri.getHost() == null ? "" : uri.getHost().toLowerCase(Locale.ROOT);
        if (host.isBlank()
                || "localhost".equals(host)
                || host.endsWith(".localhost")
                || "127.0.0.1".equals(host)
                || "0.0.0.0".equals(host)
                || "::1".equals(host)
                || host.endsWith(".local")) {
            throw new IllegalStateException(
                    name + " must be a public https URL. PayHere cannot notify localhost");
        }
    }

    private static String normalize(String value) {
        if (value == null) {
            return "";
        }
        String trimmed = value.trim();
        while (trimmed.endsWith("/")) {
            trimmed = trimmed.substring(0, trimmed.length() - 1);
        }
        return trimmed;
    }

    private static boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
