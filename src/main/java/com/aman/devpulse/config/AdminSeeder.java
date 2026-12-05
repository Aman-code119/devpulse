package com.aman.devpulse.config;

import com.aman.devpulse.ENUM.Role;
import com.aman.devpulse.ENUM.UserStatus;
import com.aman.devpulse.Repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import com.aman.devpulse.Entity.User;

import java.time.LocalDateTime;

@Configuration
@RequiredArgsConstructor
public class AdminSeeder {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Bean
    public CommandLineRunner createAdmin() {

        return args->
        {
            if(userRepository.existsByRole(Role.ADMIN))
            {
                return;
            }
            User admin=new User();
            admin.setName("System Admin");
            admin.setEmail("aman.dev.code01@gmail.com");
            admin.setPassword(passwordEncoder.encode("admin@119"));
            admin.setUserStatus(UserStatus.ACTIVATE);
            admin.setCreatedAt(LocalDateTime.now());

            admin.setRole(Role.ADMIN);
            userRepository.save(admin);
        };
    }
}
