package io.github.limuqy.easyweb.core.exception;

public class BusinessException extends RuntimeException {

    public BusinessException(Throwable cause) {
        super(cause);
    }

    public BusinessException(String message, Object... params) {
        super(String.format(message, params));
    }

    public BusinessException(Throwable cause, String message, Object... params) {
        super(String.format(message, params), cause);
    }
}
