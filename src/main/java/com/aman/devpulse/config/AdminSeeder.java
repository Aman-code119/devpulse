package com.aman.devpulse.config;

import com.aman.devpulse.ENUM.Role;
import com.aman.devpulse.ENUM.UserStatus;
import com.aman.devpulse.Repository.UserRepository;
import com.aman.devpulse.service.EmailService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import com.aman.devpulse.Entity.User;

import java.time.LocalDateTime;

@Configuration
@RequiredArgsConstructor
public class AdminSeeder implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private EmailService emailService;

    @Value("${admin.email}")
    private String adminEmail;

    @Value("${admin.temp.password}")
    private String adminTempPassword;

    @Override
    public void run(String... args)
    {
        // Agar Admin pehle se DB mein hai, toh kuch overwrite mat karo
        if (userRepository.existsByEmail(adminEmail)) {
            return;
        }

        User admin = new User();
        admin.setEmail(adminEmail);
        admin.setName("System Admin");
        admin.setPassword(passwordEncoder.encode(adminTempPassword));
        admin.setUserStatus(UserStatus.ACTIVATE);
        admin.setAuthProvider("LOCAL");
        admin.setCreatedAt(LocalDateTime.now());
        admin.setRole(Role.ADMIN); // Apna exact Role enum use karo
        admin.setIsVerified(true); // Agar verification field hai
        admin.setMustChangePassword(true); // First login par password change mandatory

        userRepository.save(admin);

        // First-time temporary password warning email

        String subject = "DevPulse Admin Account Created — Action Required";
        String message = "Hello System Admin,\n\n"
                + "Your DevPulse Admin account has been initialized with a temporary password.\n"
                + "For security reasons, you must change this password on your first login to unlock admin controls.\n\n"
                + "Regards,\n"
                + "DevPulse System";
        try {
            emailService.sendSimpleMail(adminEmail,subject,message);
        } catch (Exception e) {
            System.out.println("Failed to send admin init email: " + e.getMessage());
        }
    }
}
