package com.aman.devpulse.Repository;

import com.aman.devpulse.ENUM.ApiStatus;
import com.aman.devpulse.Entity.MonitoringApi;
import com.aman.devpulse.Entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MonitoringApiRepository extends JpaRepository<MonitoringApi,Long> {

    List<MonitoringApi> findByIsActiveTrue();
    Long countByUserId(Long UserId);
    Long countByUserIdAndIsActive(Long UserId,Boolean isActive);

    Long countByIsActive(boolean isActive);
    Long countByCurrentStatus(ApiStatus currentStatus);

    Long countByUserIdAndCurrentStatus(Long userId, ApiStatus apiStatus);

    List<MonitoringApi> findByUser(User user);

}
