package com.agrisense.alertservice.alert;

import java.time.Instant;

public record AlertResponse(
        Long id,
        String deviceId,
        String message,
        AlertSeverity severity,
        AlertStatus status,
        Instant createdAt,
        Long ruleId,
        String ruleName
) {

    public static AlertResponse from(Alert alert) {
        return new AlertResponse(
                alert.getId(),
                alert.getDeviceId(),
                alert.getMessage(),
                alert.getSeverity(),
                alert.getStatus(),
                alert.getCreatedAt(),
                alert.getRule() == null ? null : alert.getRule().getId(),
                alert.getRule() == null ? null : alert.getRule().getRuleName()
        );
    }
}
