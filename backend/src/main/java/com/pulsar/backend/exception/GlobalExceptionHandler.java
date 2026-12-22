package com.pulsar.backend.exception;

import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

@RestControllerAdvice
@RequiredArgsConstructor
public class GlobalExceptionHandler {

    private final MessageSource messageSource;

    @ExceptionHandler(ResponseStatusException.class)
    public ProblemDetail handleResponseStatusException(ResponseStatusException ex) {
        Locale locale = LocaleContextHolder.getLocale();
        String key = ex.getReason() != null ? ex.getReason() : "error.unexpected";

        String localizedMessage = messageSource.getMessage(key, null, key, locale);

        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(ex.getStatusCode(), localizedMessage);
        problemDetail.setProperty("timestamp", Instant.now());
        return problemDetail;
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleValidationException(MethodArgumentNotValidException ex) {
        Locale locale = LocaleContextHolder.getLocale();
        String titleDetail = messageSource.getMessage("validation.failed", null, "Validation failed", locale);
        String defaultErrorMsg = messageSource.getMessage("validation.invalid", null, "Invalid value", locale);

        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, titleDetail);
        problemDetail.setProperty("timestamp", Instant.now());

        Map<String, String> fieldErrors = ex.getBindingResult().getFieldErrors().stream()
                .collect(Collectors.toMap(
                        FieldError::getField,
                        error -> error.getDefaultMessage() != null ? error.getDefaultMessage() : defaultErrorMsg,
                        (existing, replacement) -> existing
                ));

        problemDetail.setProperty("errors", fieldErrors);
        return problemDetail;
    }

    @ExceptionHandler(LocalizedException.class)
    public ProblemDetail handleLocalizedException(LocalizedException ex) {
        Locale locale = LocaleContextHolder.getLocale();
        String localizedMessage = messageSource.getMessage(
                ex.getMessageKey(),
                ex.getArgs(),
                ex.getMessageKey(),
                locale
        );

        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(ex.getStatus(), localizedMessage);
        problemDetail.setProperty("timestamp", Instant.now());
        return problemDetail;
    }
}
