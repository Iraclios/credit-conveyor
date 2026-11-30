package org.example.deal.properties;

import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "app.calculator")
public record CalculatorProperties(@NotBlank String baseUrl) {
}
