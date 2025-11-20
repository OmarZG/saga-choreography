package org.zgo.common.exception;

import lombok.Getter;

/**
 * Exception base para la aplicación
 * Proporciona código de error y mensaje descriptivo
 */
@Getter
public class ApplicationException extends RuntimeException {

    private final String errorCode;
    private final int httpStatus;

    public ApplicationException(String errorCode, String message, int httpStatus) {
        super(message);
        this.errorCode = errorCode;
        this.httpStatus = httpStatus;
    }

    public ApplicationException(String errorCode, String message, int httpStatus, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
        this.httpStatus = httpStatus;
    }
}
