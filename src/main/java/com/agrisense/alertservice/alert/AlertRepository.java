package com.agrisense.alertservice.alert;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AlertRepository extends JpaRepository<Alert, Long> {

    List<Alert> findAllByOrderByCreatedAtDesc();

    List<Alert> findByDeviceIdOrderByCreatedAtDesc(String deviceId);

    Optional<Alert> findFirstByDeviceIdAndRule_IdAndStatusOrderByCreatedAtDesc(
            String deviceId,
            Long ruleId,
            AlertStatus status
    );

    Optional<Alert> findFirstByDeviceIdAndMessageAndStatusOrderByCreatedAtDesc(
            String deviceId,
            String message,
            AlertStatus status
    );

    List<Alert> findByRule_Id(Long ruleId);
}
