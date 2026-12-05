package com.aman.devpulse.Repository;

import com.aman.devpulse.Entity.TrialUsage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TrialUsageRepository extends JpaRepository<TrialUsage,Long> {

    Long countByIpAddress(String ipAddress);
    List<TrialUsage> findAllByOrderByCreatedAtDesc();
}
