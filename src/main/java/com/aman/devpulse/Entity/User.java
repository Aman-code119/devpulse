package com.aman.devpulse.Entity;

import com.aman.devpulse.ENUM.Role;
import com.aman.devpulse.ENUM.UserStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name="users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long Id;
    private String name;
    private String email;

    @Column(nullable = true)
    private String password;

    @Enumerated(EnumType.STRING)
    private Role role;

    @Enumerated(EnumType.STRING)
    private UserStatus userStatus;

    private LocalDateTime createdAt;

    @OneToMany(mappedBy ="user")
    private List<MonitoringApi> apis;

    private String profileUrl;

    private String authProvider;
    private Boolean isVerified;
    private Boolean mustChangePassword = false;
}

