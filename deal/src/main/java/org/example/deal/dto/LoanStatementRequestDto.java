package org.example.deal.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;

public record LoanStatementRequestDto(
        @Schema(example = "100000") @NotNull BigDecimal amount,
        @Schema(example = "12") @NotNull Integer term,
        @Schema(example = "Пример") @NotBlank String firstName,
        @Schema(example = "Примеров") @NotBlank String lastName,
        @Schema(example = "Примерович") String middleName,
        @Schema(example = "example@example.com") @NotBlank String email,
        @Schema(example = "1990-05-17") @NotNull LocalDate birthdate,
        @Schema(example = "1234") @NotBlank String passportSeries,
        @Schema(example = "567890") @NotBlank String passportNumber
) {
}
