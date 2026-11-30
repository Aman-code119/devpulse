package com.aman.devpulse.DTO;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class EmailMessageDTO {

    private Long apiId;
    private Integer statusCode;
    private String type;
}
