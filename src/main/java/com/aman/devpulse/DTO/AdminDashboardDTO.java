package com.aman.devpulse.DTO;

import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

@Getter
@Setter
public class AdminDashboardDTO implements Serializable {

    private Long totalUsers;
    private Long totalApis;
    private Long activeApis;
    private Long inactiveApis;
    private Long totalAlerts;
    private Long openAlerts;
    private Long resolvedAlerts;
    private Long adminCount;
    private Long userCount;
    private Long upApis;
    private Long downApis;
}
