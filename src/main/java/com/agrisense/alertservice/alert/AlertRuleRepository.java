package com.agrisense.alertservice.alert;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AlertRuleRepository extends JpaRepository<AlertRule, Long> {

    Optional<AlertRule> findByRuleName(String ruleName);

    List<AlertRule> findAllByOrderByIdDesc();
}
