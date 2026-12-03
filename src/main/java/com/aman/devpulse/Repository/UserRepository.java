package com.aman.devpulse.Repository;

import com.aman.devpulse.ENUM.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.aman.devpulse.Entity.User;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User,Long> {
    boolean existsByEmail(@NotBlank(message = "Email is required")
                          @Email(message = "Please provide a valid Email address") String email);

    Long countByRole(Role role);

    Optional<User> findByEmail(String email);

    boolean existsByRole(Role role);
}
