package com.aman.devpulse.JWT;

import com.aman.devpulse.CustomException.RefreshTokenExpiredException;
import com.aman.devpulse.Entity.RefreshToken;
import com.aman.devpulse.Repository.RefreshTokenRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.aman.devpulse.Entity.User;
import java.time.LocalDateTime;

@Service
public class RefreshTokenService {


    @Autowired
    private JwtService jwtService;

    @Autowired
    private RefreshTokenRepository refreshTokenRepository;

    //ya refreshToken ko DB ma save kr raha h
    public RefreshToken saveRefreshToken(User user, String refreshToken) {

        RefreshToken refresh = new RefreshToken();

        refresh.setToken(refreshToken);

        refresh.setUser(user);

        refresh.setExpireDate(
                LocalDateTime.now()
                        .plusDays(30));

        return refreshTokenRepository.save(refresh);
    }

    public String refreshAccessToken(String refreshToken) {

        RefreshToken token =
                refreshTokenRepository
                        .findByToken(refreshToken)
                        .orElseThrow(() ->new RefreshTokenExpiredException("Refresh Token Invalid.!"));

        if (token.getExpireDate()
                .isBefore(LocalDateTime.now()))
            throw new RefreshTokenExpiredException("Refresh Token Expired.");

        return jwtService.generateAccessToken(token.getUser().getEmail());
    }
}
