package com.aman.devpulse.DTO;

import com.aman.devpulse.ENUM.HttpMethodType;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ApiUpdateDTO {

    private String url;
    private String apiName;
    private Integer monitoringInterval;
    private HttpMethodType method;
    private Integer expectedStatusCode;
}
