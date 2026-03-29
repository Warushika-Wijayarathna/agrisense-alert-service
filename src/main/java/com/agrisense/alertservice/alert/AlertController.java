package com.agrisense.alertservice.alert;

import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/alerts")
public class AlertController {

    private final AlertService alertService;

    public AlertController(AlertService alertService) {
        this.alertService = alertService;
    }

    @GetMapping
    public List<AlertResponse> getAlerts(@RequestParam(name = "deviceId", required = false) String deviceId) {
        return alertService.getAlerts(deviceId);
    }

    @PostMapping
    public ResponseEntity<AlertResponse> createAlert(@Valid @RequestBody CreateAlertRequest request) {
        AlertResponse response = alertService.createAlert(request);
        return ResponseEntity.created(URI.create("/alerts/" + response.id())).body(response);
    }

    @GetMapping("/rules")
    public List<AlertRuleResponse> getRules() {
        return alertService.getRules();
    }

    @PostMapping("/rules")
    public ResponseEntity<AlertRuleResponse> createRule(@Valid @RequestBody AlertRuleRequest request) {
        AlertRuleResponse response = alertService.createRule(request);
        return ResponseEntity.created(URI.create("/alerts/rules/" + response.id())).body(response);
    }

    @PutMapping("/rules/{id}")
    public AlertRuleResponse updateRule(@PathVariable("id") Long id, @Valid @RequestBody AlertRuleRequest request) {
        return alertService.updateRule(id, request);
    }

    @DeleteMapping("/rules/{id}")
    public ResponseEntity<Void> deleteRule(@PathVariable("id") Long id) {
        alertService.deleteRule(id);
        return ResponseEntity.noContent().build();
    }
}
