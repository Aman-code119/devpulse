package com.aman.devpulse.Entity;

import com.aman.devpulse.ENUM.ApiStatus;
import com.aman.devpulse.ENUM.HttpMethodType;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.validator.constraints.URL;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Table(name="monitoring_apis")
public class MonitoringApi {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long Id;

    @NotBlank(message = "Please Enter API name")
    private String apiName;

    @NotBlank(message = "Please Enter URL")
    @URL(message = "Please enter a Valid URL")
    private String url;

    @Enumerated(EnumType.STRING)
    private HttpMethodType method;

    private Integer monitorInterval;

    private Boolean isActive;
    private LocalDateTime createdAt;

    @ManyToOne
    @JoinColumn(name="user_id")
    private User user;

    @Enumerated(EnumType.STRING)
    private ApiStatus currentStatus;


    @OneToMany(
            mappedBy = "api",
            cascade = CascadeType.REMOVE,
            orphanRemoval = true
    )
    private List<Alert> alerts;

    // API delete hone par associated logs bhi delete honge
    @OneToMany(
            mappedBy = "api",
            cascade = CascadeType.REMOVE,
            orphanRemoval = true
    )
    private List<MonitoringLog> log;

    //BLACK-BOX Fields
    @Column(columnDefinition = "TEXT")
    private String headerJson;   //JSON string: {"Authorization":"Bearer ..."}

    @Column(columnDefinition = "TEXT")
    private String requestBody;   // Raw JSON payload for POST/PUT/PATCH

    private Integer expectedStatusCode;  // Optional: e.g. 200, 201, 204 (null = any 2xx)
}
