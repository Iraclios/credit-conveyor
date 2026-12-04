package org.example.deal.exception;

import java.util.UUID;

public class StatementNotFoundException extends RuntimeException {
    public StatementNotFoundException(UUID id) {
        super("Statement is not found: " + id);
    }
}
