package com.aman.devpulse.Entity;

import com.aman.devpulse.ENUM.ApiStatus;
import com.aman.devpulse.ENUM.HttpMethodType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Table(name="trial_usage")
@Entity
public class TrialUsage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String ipAddress;
    private String testedUrl;

    @Enumerated(EnumType.STRING)
    private HttpMethodType method;

    @Enumerated(EnumType.STRING)
    private ApiStatus status;// UP / DOWN

    private Integer statusCode;
    private Long responseTime;

    @Column(length = 1000)
    private String reason;

    @Column(length = 1000)
    private String suggestion;

    private LocalDateTime createdAt;
}
