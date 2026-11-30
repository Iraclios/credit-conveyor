package org.example.deal.dto;

import org.example.deal.model.ApplicationStatus;
import org.example.deal.model.ChangeType;

import java.time.LocalDateTime;

public record StatementStatusHistoryDto(
        ApplicationStatus status,
        LocalDateTime time,
        ChangeType changeType
) {
}
