package org.example.order.exception;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AppException extends RuntimeException {

    protected String code;
    protected int status = 500;

    public AppException(String message) {
        super(message);
    }

    public AppException(String code, String message) {
        super(message);
        this.code = code;
    }

    public AppException(String code, String message, Throwable cause) {
        super(message, cause);
        this.code = code;
    }

    public AppException status(int status) {
        this.status = status;
        return this;
    }
}
