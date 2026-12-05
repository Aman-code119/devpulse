package com.aman.devpulse.DTO;

import com.aman.devpulse.ENUM.HttpMethodType;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class TrialCheckRequestDTO {

    private String url;

    @Enumerated(EnumType.STRING)
    private HttpMethodType method;
}
