package com.aman.devpulse.GoodJSONFormat;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
public class ApiResponse<T> {
    private boolean sucess;
    private String message;
    private T data;  // isma hm apna saved user ka object bhej sakta h
    private LocalDateTime timeStamp;
}
