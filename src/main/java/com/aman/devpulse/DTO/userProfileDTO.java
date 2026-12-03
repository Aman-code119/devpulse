package com.aman.devpulse.DTO;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class userProfileDTO {

        private Long id;
        private String name;
        private String email;
        private String role;
        private String profileImageUrl;
        private LocalDateTime createdAt;
    }
