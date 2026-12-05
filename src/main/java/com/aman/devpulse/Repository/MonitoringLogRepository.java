package com.aman.devpulse.Repository;

import com.aman.devpulse.Entity.MonitoringLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface MonitoringLogRepository extends JpaRepository<MonitoringLog,Long> {

    List<MonitoringLog> findByApiId(Long ApiId);
    MonitoringLog findTopByApiIdOrderByCreatedAtDesc(Long apiId);

    @Query("""
              SELECT AVG(m.responseTime)
              FROM MonitoringLog m
    """)
    Double findAverageResponseTime();

    void deleteByCreatedAtBefore(LocalDateTime localDateTime);
}
