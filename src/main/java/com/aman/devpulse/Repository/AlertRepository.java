package com.aman.devpulse.Repository;

import com.aman.devpulse.ENUM.AlertStatus;
import com.aman.devpulse.Entity.Alert;
import com.aman.devpulse.Entity.MonitoringApi;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AlertRepository extends JpaRepository<Alert,Long> {

    Alert findByApiAndStatus(
            MonitoringApi api,
            AlertStatus status
    );

    Long countByApiUserId(Long UserId);
    Long countByApiUserIdAndStatus(Long UserId,AlertStatus status);

    List<Alert> findByApiUserIdAndStatus(
            Long userId,
            AlertStatus status
    );

    Long countByStatus(AlertStatus status);
}
