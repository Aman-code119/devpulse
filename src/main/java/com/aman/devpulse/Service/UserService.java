package com.aman.devpulse.Service;

import com.aman.devpulse.CustomException.AccessDeniedException;
import com.aman.devpulse.CustomException.UserAlredyExistsException;
import com.aman.devpulse.CustomException.UserNotFoundException;
import com.aman.devpulse.DTO.createUserDTO;
import com.aman.devpulse.ENUM.Role;
import com.aman.devpulse.ENUM.UserStatus;
import com.aman.devpulse.Repository.RefreshTokenRepository;
import com.aman.devpulse.Repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import com.aman.devpulse.Entity.User;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private RefreshTokenRepository refreshTokenRepository;


    public  User createUser(createUserDTO createUserDTO)
    {
        if(userRepository.existsByEmail(createUserDTO.getEmail()))
        {
            throw new UserAlredyExistsException("Email is alredy exists!");
        }

        User user=new User();

        user.setName(createUserDTO.getName());
        user.setEmail(createUserDTO.getEmail());
        user.setPassword(passwordEncoder.encode(createUserDTO.getPassword()));
        user.setCreatedAt(LocalDateTime.now());
        user.setUserStatus(UserStatus.ACTIVATE);

        if(userRepository.countByRole(Role.ADMIN)==0)
            user.setRole(Role.ADMIN);
        else
            user.setRole(Role.USER);

        return userRepository.save(user);
    }

    @Transactional
    public void logout() {
        User currentUser=getCurrentUser();
        refreshTokenRepository.deleteByUser(currentUser);
    }

    //helper method
    public User getCurrentUser()
    {
        Authentication authentication=SecurityContextHolder.getContext().getAuthentication();

        if(authentication==null||!authentication.isAuthenticated()||authentication instanceof AnonymousAuthenticationToken)
            throw new AccessDeniedException("User Not Authenticated");

        String email =authentication.getName();

        return userRepository.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException("User Not Found"));
    }
}
