package lk.ijse.drras.exception;

import org.springframework.http.HttpStatus;

public class CustomException extends ApiException {
    public CustomException(String message) {
        super(message, HttpStatus.BAD_REQUEST);
    }
}
