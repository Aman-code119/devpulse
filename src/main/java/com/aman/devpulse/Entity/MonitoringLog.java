package com.aman.devpulse.Entity;

import com.aman.devpulse.ENUM.ApiStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.Date;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Table(name="monitoring_logs")
public class MonitoringLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long Id;

    @Enumerated(EnumType.STRING)
    private ApiStatus status;

    private Long responseTime; //150 ms

    private  Integer statusCode;  //200,404 is tarah ssa
    private LocalDateTime createdAt;

    @ManyToOne
    @JoinColumn(name="api_id")
    private MonitoringApi api;
}
