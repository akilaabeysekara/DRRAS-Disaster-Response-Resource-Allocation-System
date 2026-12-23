package lk.ijse.drras.service.mail;

import java.io.IOException;
import java.io.InputStream;

/**
 * Official DRRAS logo used as an inline email image. Bytes come from the
 * backend classpath so production mail does not depend on a public URL or a
 * local filesystem path.
 */
public final class DrrasEmailLogo {

    public static final String CONTENT_ID = "drras-logo";
    public static final String CID_SRC = "cid:" + CONTENT_ID;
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
