package com.aman.devpulse.JWT;

import com.aman.devpulse.CustomException.UserNotFoundException;
import com.aman.devpulse.DTO.LoginDTO;
import com.aman.devpulse.DTO.LoginResponseDTO;
import com.aman.devpulse.Repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import com.aman.devpulse.Entity.User;

import java.time.Instant;

@Service
public class AuthenticationService {

    @Autowired
    private JwtService jwtService;


    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RefreshTokenService refreshTokenService;

    @Autowired
    private AuthenticationManager authenticationManager;

    public LoginResponseDTO login(LoginDTO request)
    {
        Authentication authentication=authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPassword()
                )
        );

        User user=userRepository.findByEmail(request.getEmail())
                .orElseThrow(()->new UserNotFoundException("User Not Found!"));

        LoginResponseDTO response = new LoginResponseDTO();

        String accessToken=jwtService.generateAccessToken(request.getEmail());
        String refreshToken= jwtService.generateRefreshToken(request.getEmail());

        refreshTokenService.saveRefreshToken(user,refreshToken);

        UserDetails userDetails=(UserDetails) authentication.getPrincipal();
        response.setEmail(userDetails.getUsername());
        response.setAccessToken(accessToken);
        response.setRefreshToken(refreshToken);
        response.setMustChangePassword(Boolean.TRUE.equals(user.getMustChangePassword()));
        response.setRole(userDetails.getAuthorities().toString());

        return response;
    }
}
