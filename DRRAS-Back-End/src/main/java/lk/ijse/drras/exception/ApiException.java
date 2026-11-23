package lk.ijse.drras.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

/**
 * Base type for business exceptions that map directly to an HTTP status.
 * Subclasses decide the status; GlobalExceptionHandler turns them into an APIResponse.
 */
@Getter
public abstract class ApiException extends RuntimeException {

    private final HttpStatus status;

    protected ApiException(String message, HttpStatus status) {
        super(message);
        this.status = status;
    }
}
