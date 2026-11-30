package org.example.deal.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ScoringDataDto(
        BigDecimal amount,
        Integer term,
        String firstName,
        String lastName,
        String middleName,
        LocalDate birthdate,
        String passportSeries,
        String passportNumber,
        Boolean isInsuranceEnabled,
        Boolean isSalaryClient
) {
}
