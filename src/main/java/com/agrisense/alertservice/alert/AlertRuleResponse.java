package com.agrisense.alertservice.alert;

public record AlertRuleResponse(
        Long id,
        String ruleName,
        String metric,
        String operator,
        double threshold,
        AlertSeverity severity,
        boolean active
) {

    public static AlertRuleResponse from(AlertRule alertRule) {
        return new AlertRuleResponse(
                alertRule.getId(),
                alertRule.getRuleName(),
                alertRule.getMetric(),
                alertRule.getOperator(),
                alertRule.getThreshold(),
                alertRule.getSeverity(),
                alertRule.isActive()
        );
    }
}
