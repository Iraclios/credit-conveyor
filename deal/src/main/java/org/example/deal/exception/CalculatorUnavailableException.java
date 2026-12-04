package org.example.deal.exception;

public class CalculatorUnavailableException extends RuntimeException {
    public CalculatorUnavailableException(String message, Throwable cause) {
        super(message, cause);
    }
}
