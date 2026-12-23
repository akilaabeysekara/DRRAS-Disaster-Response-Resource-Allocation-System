package lk.ijse.drras.exception;

import org.springframework.http.HttpStatus;

/**
 * A document could not be produced. The HTTP mapping stays generic so PDF internals
 * and donor values are not returned to the caller.
 */
public class DocumentGenerationException extends ApiException {

    public DocumentGenerationException(String message) {
        super(message, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    public DocumentGenerationException(String message, Throwable cause) {
        super(message, HttpStatus.INTERNAL_SERVER_ERROR);
        initCause(cause);
    }
}
