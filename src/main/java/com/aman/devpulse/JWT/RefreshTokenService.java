package com.aman.devpulse.JWT;

import com.aman.devpulse.CustomException.RefreshTokenExpiredException;
import com.aman.devpulse.Entity.RefreshToken;
import com.aman.devpulse.Repository.RefreshTokenRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.aman.devpulse.Entity.User;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

@Service
public class RefreshTokenService {


    @Autowired
    private JwtService jwtService;

    @Autowired
    private RefreshTokenRepository refreshTokenRepository;

    //ya refreshToken ko DB ma save kr raha h
    public RefreshToken saveRefreshToken(User user, String token) {

        RefreshToken refreshToken=refreshTokenRepository.findByUser(user)
                .orElse(new RefreshToken());

        refreshToken.setUser(user);
        refreshToken.setToken(token);
        refreshToken.setExpireDate(Instant.now().plus(30, ChronoUnit.DAYS));

        return refreshTokenRepository.save(refreshToken);
    }

    public String refreshAccessToken(String refreshToken) {

        RefreshToken token =
                refreshTokenRepository.findByToken(refreshToken)
                        .orElseThrow(() ->new RefreshTokenExpiredException("Refresh Token Invalid.!"));

        if (token.getExpireDate().isBefore(Instant.now()))
            throw new RefreshTokenExpiredException("Refresh Token Expired.");

        return jwtService.generateAccessToken(token.getUser().getEmail());
    }
}
