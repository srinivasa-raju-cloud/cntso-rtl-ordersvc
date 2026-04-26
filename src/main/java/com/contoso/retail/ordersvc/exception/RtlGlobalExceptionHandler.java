package com.contoso.retail.ordersvc.exception;

import com.contoso.retail.ordersvc.model.response.RtlApiErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.stream.Collectors;

/**
 * Centralised exception handler for cntso-rtl-ordersvc.
 *
 * <p>Error codes follow: CNTSO-RTL-{DOMAIN}-{NUMBER}
 * e.g. CNTSO-RTL-ORD-001 = order not found
 *      CNTSO-RTL-ORD-002 = validation failure
 *      CNTSO-RTL-ORD-500 = internal error
 */
@Slf4j
@RestControllerAdvice
public class RtlGlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<RtlApiErrorResponse> handleValidationException(
            MethodArgumentNotValidException ex, HttpServletRequest httpRequest) {

        var fieldErrors = ex.getBindingResult().getFieldErrors().stream()
                .collect(Collectors.toMap(
                        FieldError::getField,
                        f -> f.getDefaultMessage() != null ? f.getDefaultMessage() : "Invalid value",
                        (existing, replacement) -> existing));

        return ResponseEntity.badRequest().body(RtlApiErrorResponse.builder()
                .correlationId(httpRequest.getHeader("X-Correlation-ID"))
                .errorCode("CNTSO-RTL-ORD-002")
                .errorMessage("Request validation failed — check fieldValidationErrors")
                .fieldValidationErrors(fieldErrors)
                .build());
    }

    @ExceptionHandler(RtlOrderNotFoundException.class)
    public ResponseEntity<RtlApiErrorResponse> handleRtlOrderNotFoundException(
            RtlOrderNotFoundException ex, HttpServletRequest httpRequest) {

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(RtlApiErrorResponse.builder()
                .correlationId(httpRequest.getHeader("X-Correlation-ID"))
                .errorCode("CNTSO-RTL-ORD-001")
                .errorMessage(ex.getMessage())
                .build());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<RtlApiErrorResponse> handleGenericException(
            Exception ex, HttpServletRequest httpRequest) {

        log.error("Unhandled exception in cntso-rtl-ordersvc", ex);
        return ResponseEntity.internalServerError().body(RtlApiErrorResponse.builder()
                .correlationId(httpRequest.getHeader("X-Correlation-ID"))
                .errorCode("CNTSO-RTL-ORD-500")
                .errorMessage("An unexpected error occurred. Contact platform-support@contoso.com")
                .build());
    }
}
