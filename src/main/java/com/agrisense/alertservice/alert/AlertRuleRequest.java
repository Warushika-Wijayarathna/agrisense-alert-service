package com.agrisense.alertservice.alert;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public record AlertRuleRequest(
        @NotBlank String ruleName,
        @NotBlank String metric,
        @NotBlank String operator,
        @NotNull @PositiveOrZero Double threshold,
        @NotNull AlertSeverity severity,
        @NotNull Boolean active
) {
}
