package com.aman.devpulse.DTO;

import com.aman.devpulse.ENUM.HttpMethodType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.validator.constraints.URL;

@Getter
@Setter
public class RequestMonitoringApiDTO {

    @NotBlank(message = "Please Enter API name")
    private String apiName;

    @NotBlank(message = "Please Enter URL")
    @URL(message = "Please enter a Valid URL")
    private String url;

    @NotNull(message = "HTTP Methods is required")
    private HttpMethodType method;

    private Integer monitoringInterval;
}