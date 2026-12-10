package com.aman.devpulse.DTO;

import com.aman.devpulse.ENUM.HttpMethodType;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.validator.constraints.URL;

import java.util.Map;

@Getter
@Setter
public class MonitoringApiRequestDTO {

    @NotBlank(message = "Please Enter API name")
    private String apiName;

    @NotBlank(message = "Please Enter URL")
    @URL(message = "Please enter a Valid URL")
    private String url;

    @NotNull(message = "HTTP Methods is required")
    private HttpMethodType method;

    private Integer monitoringInterval;


    //BLACK BOX
    private Map<String,String> headers;
    private String requestBody;

    @Min(value=100,message="Expected status code must be between 100 ans 599")
    @Max(value=599,message="Expected status code must be between 100 and 599")
    private Integer expectedStatusCode;
}