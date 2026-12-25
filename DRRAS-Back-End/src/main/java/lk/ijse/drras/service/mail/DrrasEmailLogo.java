package lk.ijse.drras.service.mail;

import java.io.IOException;
import java.io.InputStream;

/**
 * Official DRRAS logo used in transactional mail. The HTML header loads the
 * public site image so mobile clients do not receive a separate image file.
 * The classpath copy remains the packaged official asset.
 */
public final class DrrasEmailLogo {

    public static final String PUBLIC_SRC = "https://drras.akilaabeysekara.com/images/drras-logo.png";
    public static final String RESOURCE = "/images/drras-logo.png";
    public static final String CONTENT_TYPE = "image/png";

    private static final byte[] BYTES = load();

    private DrrasEmailLogo() {
    }

    public static boolean present() {
        return BYTES.length > 0;
    }

    public static byte[] bytes() {
        return BYTES.clone();
    }

    private static byte[] load() {
        try (InputStream stream = DrrasEmailLogo.class.getResourceAsStream(RESOURCE)) {
            if (stream == null) {
                return new byte[0];
            }
            return stream.readAllBytes();
        } catch (IOException exception) {
            return new byte[0];
        }
    }
}
