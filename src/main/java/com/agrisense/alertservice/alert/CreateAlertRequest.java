package com.agrisense.alertservice.alert;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateAlertRequest(
        @NotBlank String deviceId,
        @NotBlank String message,
        @NotNull AlertSeverity severity,
        Long ruleId
) {
}
