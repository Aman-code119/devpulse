package com.aman.devpulse.JWT;

import com.aman.devpulse.CustomException.UserNotFoundException;
import com.aman.devpulse.ENUM.UserStatus;
import com.aman.devpulse.Repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import com.aman.devpulse.Entity.User;
@Service
public class CustomUserDetailService implements UserDetailsService {

    @Autowired
    private UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException
    {

        System.out.println(
                "EMAIL RECEIVED = " + email
        );
        User user=userRepository.findByEmail(email)
                .orElseThrow(()-> new UserNotFoundException("User Not Found!"));

        return org.springframework.security.core.userdetails
                .User
                .builder()
                .username(user.getEmail())
                .password(user.getPassword())
                .roles(user.getRole().name())
                .disabled(user.getUserStatus()== UserStatus.DEACTIVATE)
                .build();
    }
}
