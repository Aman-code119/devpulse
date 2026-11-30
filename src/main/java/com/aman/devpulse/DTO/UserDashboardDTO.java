package com.aman.devpulse.DTO;

import lombok.Getter;
import lombok.Setter;
import org.springframework.cache.annotation.Cacheable;

import java.io.Serializable;

@Getter
@Setter
public class UserDashboardDTO implements Serializable {
    private Long totalApis;
    private Long activeApis;
    private Long inActiveApis;
    private Long totalAlerts;
    private Long openAlerts;
    private Long resolvedAlerts;
    private Long upApis;
    private Long downApis;
}
