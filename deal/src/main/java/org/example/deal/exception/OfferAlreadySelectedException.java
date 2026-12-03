package org.example.deal.exception;

import org.example.deal.model.ApplicationStatus;

import java.util.UUID;

public class OfferAlreadySelectedException extends RuntimeException {
    public OfferAlreadySelectedException(UUID statementId, ApplicationStatus status) {
        super("Offer is already selected for statement: " + statementId + " (status: " + status + ")");
    }
}
