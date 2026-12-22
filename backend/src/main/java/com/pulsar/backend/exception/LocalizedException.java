package com.pulsar.backend.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class LocalizedException extends RuntimeException {

    private final HttpStatus status;
    private final String messageKey;
    private final Object[] args;

    public LocalizedException(HttpStatus status, String messageKey, Object... args) {
        super(messageKey);
        this.status = status;
        this.messageKey = messageKey;
        this.args = args;
    }

    public static LocalizedException badRequest(String key, Object... args) {
        return new LocalizedException(HttpStatus.BAD_REQUEST, key, args);
    }

    public static LocalizedException unauthorized(String key, Object... args) {
        return new LocalizedException(HttpStatus.UNAUTHORIZED, key, args);
    }

    public static LocalizedException forbidden(String key, Object... args) {
        return new LocalizedException(HttpStatus.FORBIDDEN, key, args);
    }

    public static LocalizedException notFound(String key, Object... args) {
        return new LocalizedException(HttpStatus.NOT_FOUND, key, args);
    }
}
