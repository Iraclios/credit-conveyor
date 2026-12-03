package org.example.deal.dto;

import java.time.LocalDateTime;
import org.example.deal.model.ApplicationStatus;
import org.example.deal.model.ChangeType;

public record StatementStatusHistoryDto(ApplicationStatus status, LocalDateTime time, ChangeType changeType) {}
