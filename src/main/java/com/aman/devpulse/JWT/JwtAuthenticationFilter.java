package com.aman.devpulse.JWT;

import com.aman.devpulse.CustomException.AccessTokenExpiredException;
import io.jsonwebtoken.ExpiredJwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.servlet.HandlerExceptionResolver;

import java.io.IOException;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    @Autowired
    @Qualifier("handlerExceptionResolver")
    private HandlerExceptionResolver handlerExceptionResolver;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private CustomUserDetailService customUserDetailService;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {

        //asa krna sa ya vali request par JwtAuthenticationFilter accessToken ko check nhi kraga is request par
        String path=request.getServletPath();
        if(path.equals(("/checklog/refresh-token")))
        {
            filterChain.doFilter(request,response);
            return;
        }

        String authHeader = request.getHeader("Authorization");

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(
                    request,
                    response
            );
            return;
        }

        String token = authHeader.substring(7);

        String email=null;
        try
        {
            email = jwtService.extractUsername(token);
        }catch (ExpiredJwtException ex)
        {
            handlerExceptionResolver.resolveException(request,response,null,new AccessTokenExpiredException("Access token expired.!"));
            return;
        }

        if (email != null &&
                SecurityContextHolder
                        .getContext()
                        .getAuthentication() == null) {

            UserDetails userDetails = customUserDetailService
                    .loadUserByUsername(
                            email
                    );

            //check krna ki user ka status active h ya inactive h
            if (!userDetails.isEnabled()) {
                handlerExceptionResolver.resolveException(
                        request,
                        response,
                        null,
                        new DisabledException("Your account is inactive")
                );
                return;
            }


            if (jwtService.isTokenValid(token, userDetails)) {

                UsernamePasswordAuthenticationToken
                        authToken = new UsernamePasswordAuthenticationToken(
                                userDetails,
                                null,
                                userDetails.getAuthorities()
                        );

                authToken.setDetails(
                        new WebAuthenticationDetailsSource()
                                .buildDetails(
                                        request
                                )
                );

                SecurityContextHolder
                        .getContext()
                        .setAuthentication(authToken);
            }
        }

        filterChain.doFilter(
                request,
                response
        );
    }
}
