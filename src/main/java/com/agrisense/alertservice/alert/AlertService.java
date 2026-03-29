package com.agrisense.alertservice.alert;

import com.agrisense.alertservice.shared.DuplicateResourceException;
import com.agrisense.alertservice.shared.ResourceNotFoundException;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class AlertService {

    private final AlertRuleRepository alertRuleRepository;
    private final AlertRepository alertRepository;

    public AlertService(AlertRuleRepository alertRuleRepository, AlertRepository alertRepository) {
        this.alertRuleRepository = alertRuleRepository;
        this.alertRepository = alertRepository;
    }

    public AlertRuleResponse createRule(AlertRuleRequest request) {
        ensureRuleNameUnique(request.ruleName(), null);

        AlertRule alertRule = new AlertRule();
        apply(alertRule, request);
        return AlertRuleResponse.from(alertRuleRepository.save(alertRule));
    }

    public AlertRuleResponse updateRule(Long id, AlertRuleRequest request) {
        AlertRule alertRule = alertRuleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Alert rule not found for id: " + id));

        ensureRuleNameUnique(request.ruleName(), id);
        apply(alertRule, request);
        return AlertRuleResponse.from(alertRuleRepository.save(alertRule));
    }

    public void deleteRule(Long id) {
        AlertRule alertRule = alertRuleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Alert rule not found for id: " + id));

        for (Alert alert : alertRepository.findByRule_Id(id)) {
            alert.setRule(null);
        }

        alertRuleRepository.delete(alertRule);
    }

    @Transactional(readOnly = true)
    public List<AlertRuleResponse> getRules() {
        return alertRuleRepository.findAllByOrderByIdDesc()
                .stream()
                .map(AlertRuleResponse::from)
                .toList();
    }

    public AlertResponse createAlert(CreateAlertRequest request) {
        AlertRule rule = null;
        if (request.ruleId() != null) {
            rule = alertRuleRepository.findById(request.ruleId())
                    .orElseThrow(() -> new ResourceNotFoundException("Alert rule not found for id: " + request.ruleId()));
        }

        Optional<Alert> existingAlert = findExistingOpenAlert(request, rule);
        if (existingAlert.isPresent()) {
            return AlertResponse.from(existingAlert.get());
        }

        Alert alert = new Alert();
        alert.setDeviceId(request.deviceId());
        alert.setMessage(request.message());
        alert.setSeverity(request.severity());
        alert.setStatus(AlertStatus.OPEN);
        alert.setCreatedAt(Instant.now());
        alert.setRule(rule);

        return AlertResponse.from(alertRepository.save(alert));
    }

    @Transactional(readOnly = true)
    public List<AlertResponse> getAlerts(String deviceId) {
        List<Alert> alerts = deviceId == null || deviceId.isBlank()
                ? alertRepository.findAllByOrderByCreatedAtDesc()
                : alertRepository.findByDeviceIdOrderByCreatedAtDesc(deviceId);

        return alerts.stream()
                .map(AlertResponse::from)
                .toList();
    }

    private Optional<Alert> findExistingOpenAlert(CreateAlertRequest request, AlertRule rule) {
        if (rule != null) {
            return alertRepository.findFirstByDeviceIdAndRule_IdAndStatusOrderByCreatedAtDesc(
                    request.deviceId(),
                    rule.getId(),
                    AlertStatus.OPEN
            );
        }

        return alertRepository.findFirstByDeviceIdAndMessageAndStatusOrderByCreatedAtDesc(
                request.deviceId(),
                request.message(),
                AlertStatus.OPEN
        );
    }

    private void ensureRuleNameUnique(String ruleName, Long currentId) {
        alertRuleRepository.findByRuleName(ruleName).ifPresent(existing -> {
            if (currentId == null || !existing.getId().equals(currentId)) {
                throw new DuplicateResourceException("Alert rule already exists: " + ruleName);
            }
        });
    }

    private void apply(AlertRule alertRule, AlertRuleRequest request) {
        alertRule.setRuleName(request.ruleName());
        alertRule.setMetric(request.metric());
        alertRule.setOperator(request.operator());
        alertRule.setThreshold(request.threshold());
        alertRule.setSeverity(request.severity());
        alertRule.setActive(request.active());
    }
}
