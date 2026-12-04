package org.example.deal.exception;

import java.util.UUID;
import org.example.deal.model.ApplicationStatus;

public class OfferAlreadySelectedException extends RuntimeException {
    public OfferAlreadySelectedException(UUID statementId, ApplicationStatus status) {
        super("Offer is already selected for statement: " + statementId + " (status: " + status + ")");
    }
}
