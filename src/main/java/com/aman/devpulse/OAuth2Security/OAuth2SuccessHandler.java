package com.aman.devpulse.OAuth2Security;

import com.aman.devpulse.ENUM.Role;
import com.aman.devpulse.ENUM.UserStatus;
import com.aman.devpulse.Entity.User;
import org.springframework.beans.factory.annotation.Value;
import com.aman.devpulse.JWT.JwtService;
import com.aman.devpulse.JWT.RefreshTokenService;
import com.aman.devpulse.Repository.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;

@Component
public class OAuth2SuccessHandler extends SimpleUrlAuthenticationSuccessHandler {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private RefreshTokenService refreshTokenService;

    @Value("${FRONTEND_URL:http://localhost:5173}")
    private String frontendUrl;


    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication) throws IOException {
        OAuth2User oAuth2User=(OAuth2User) authentication.getPrincipal();
        String email=oAuth2User.getAttribute("email");
        String name=oAuth2User.getAttribute("name");
        String picture=oAuth2User.getAttribute("picture");

        User user=userRepository.findByEmail(email)
                .orElseGet(()->
                {
                    User newUser=new User();
                    newUser.setEmail(email);
                    newUser.setName(name);
                    newUser.setProfileUrl(picture);
                    newUser.setPassword(null);
                    newUser.setAuthProvider("GOOGLE");
                    newUser.setRole(Role.USER);
                    newUser.setUserStatus(UserStatus.ACTIVATE);
                    newUser.setCreatedAt(LocalDateTime.now());

                    return userRepository.save(newUser);
                });

        String accessToken=jwtService.generateAccessToken(user.getEmail());
        String refreshToken=jwtService.generateRefreshToken(user.getEmail());

        refreshTokenService.saveRefreshToken(user,refreshToken);


        String targetUrl = frontendUrl + "/oauth2/callback"
                + "?accessToken=" + URLEncoder.encode(accessToken, StandardCharsets.UTF_8)
                + "&refreshToken=" + URLEncoder.encode(refreshToken, StandardCharsets.UTF_8)
                + "&role=" + URLEncoder.encode(user.getRole().name(), StandardCharsets.UTF_8);

        getRedirectStrategy().sendRedirect(request, response, targetUrl);
    }
}
