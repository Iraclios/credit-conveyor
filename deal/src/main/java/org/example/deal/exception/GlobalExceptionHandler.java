package org.example.deal.exception;

import lombok.extern.slf4j.Slf4j;
import org.example.deal.dto.ErrorDto;
import org.jspecify.annotations.NonNull;
import org.springframework.http.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.util.stream.Collectors;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    @ExceptionHandler(CalculatorRejectedException.class)
    public ResponseEntity<Object> handleCalculatorRejected(CalculatorRejectedException e) {
        log.warn("Calculator rejected request: {}", e.getMessage());
        return build(HttpStatus.BAD_REQUEST, e.getMessage());
    }

    @ExceptionHandler(StatementNotFoundException.class)
    public ResponseEntity<Object> handleNotFound(StatementNotFoundException e) {
        log.warn("Statement not found: {}", e.getMessage());
        return build(HttpStatus.NOT_FOUND, e.getMessage());
    }

    @ExceptionHandler(CalculatorUnavailableException.class)
    public ResponseEntity<Object> handleCalculatorUnavailable(CalculatorUnavailableException e) {
        log.error("Calculator unavailable: {}", e.getMessage(), e);
        return build(HttpStatus.BAD_GATEWAY, e.getMessage());
    }

    @ExceptionHandler(OfferAlreadySelectedException.class)
    public ResponseEntity<Object> handleOfferAlreadySelected(OfferAlreadySelectedException e) {
        log.warn("Offer already selected: {}", e.getMessage());
        return build(HttpStatus.CONFLICT, e.getMessage());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Object> handleUnexpected(Exception e) {
        log.error("Unexpected error", e);
        return build(HttpStatus.INTERNAL_SERVER_ERROR, "Internal server error");
    }

    @Override
    protected ResponseEntity<Object> handleExceptionInternal(@NonNull Exception ex,
                                                             Object body,
                                                             @NonNull HttpHeaders headers,
                                                             @NonNull HttpStatusCode statusCode,
                                                             @NonNull WebRequest request) {
        String message;
        if (ex instanceof MethodArgumentNotValidException manv) {
            message = manv.getBindingResult().getFieldErrors().stream()
                    .map(err -> err.getField() + ": " + err.getDefaultMessage())
                    .collect(Collectors.joining("; "));
            log.warn("Validation failed: {}", message);
        } else if (body instanceof ProblemDetail problem && problem.getDetail() != null) {
            message = problem.getDetail();
            log.warn("Request error {}: {}", statusCode.value(), message);
        } else {
            message = ex.getMessage();
            log.warn("Request error {}: {}", statusCode.value(), message);
        }
        return ResponseEntity.status(statusCode)
                .headers(headers)
                .body(ErrorDto.of(statusCode.value(), message));
    }

    private ResponseEntity<Object> build(HttpStatus status, String message) {
        return ResponseEntity.status(status).body(ErrorDto.of(status.value(), message));
    }
}
