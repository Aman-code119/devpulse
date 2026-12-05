package com.aman.devpulse.service;

import com.aman.devpulse.CustomException.UserNotFoundException;
import com.aman.devpulse.DTO.LoginDTO;
import com.aman.devpulse.DTO.LoginResponseDTO;
import com.aman.devpulse.Entity.User;
import com.aman.devpulse.JWT.AuthenticationService;
import com.aman.devpulse.JWT.JwtService;
import com.aman.devpulse.JWT.RefreshTokenService;
import com.aman.devpulse.Repository.UserRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AuthenticationServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private JwtService jwtService;

    @Mock
    private RefreshTokenService refreshTokenService;

    @InjectMocks
    private AuthenticationService authService;

    @AfterEach
    void cleanup() {

        SecurityContextHolder.clearContext();
    }

    @Test
    void shouldLoginSuccessfully() {

        LoginDTO request = new LoginDTO();

        request.setEmail("aman@gmail.com");
        request.setPassword("123456");

        Authentication authentication =
                mock(Authentication.class);

        UserDetails userDetails =
                mock(UserDetails.class);

        when(authenticationManager.authenticate(any()))
                .thenReturn(authentication);

        when(userRepository.findByEmail(
                "aman@gmail.com"
        )).thenReturn(
                Optional.of(new User())
        );

        when(jwtService.generateAccessToken(
                "aman@gmail.com"
        )).thenReturn("access-token");

        when(jwtService.generateRefreshToken(
                "aman@gmail.com"
        )).thenReturn("refresh-token");

        when(authentication.getPrincipal())
                .thenReturn(userDetails);

        when(userDetails.getUsername())
                .thenReturn("aman@gmail.com");

        when(userDetails.getAuthorities())
                .thenReturn(List.of());

        LoginResponseDTO response =
                authService.login(request);

        assertNotNull(response);

        assertEquals(
                "access-token",
                response.getAccessToken()
        );

        assertEquals(
                "refresh-token",
                response.getRefreshToken()
        );
    }

    @Test
    void shouldThrowExceptionWhenUserNotFound() {

        LoginDTO request =
                new LoginDTO();

        request.setEmail("aman@gmail.com");

        Authentication auth =
                mock(Authentication.class);

        when(authenticationManager.authenticate(any()))
                .thenReturn(auth);

        when(userRepository.findByEmail(
                anyString()
        ))
                .thenReturn(
                        Optional.empty()
                );

        assertThrows(
                UserNotFoundException.class,
                () ->
                        authService.login(request)
        );
    }

//    @Test
//    void shouldSaveRefreshToken() {
//
//        // login call
//
//        verify(refreshTokenService)
//                .saveRefreshToken(
//                        any(User.class),
//                        anyString()
//                );
//
//        verify(jwtService)
//                .generateAccessToken(
//                        "aman@gmail.com"
//                );
//
//        verify(jwtService)
//                .generateRefreshToken(
//                        "aman@gmail.com"
//                );
//    }
}
