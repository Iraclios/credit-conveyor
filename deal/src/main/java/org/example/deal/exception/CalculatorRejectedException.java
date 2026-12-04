package org.example.deal.exception;

public class CalculatorRejectedException extends RuntimeException {
    public CalculatorRejectedException(String message) {
        super(message);
    }
}
