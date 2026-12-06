package com.aman.devpulse.config;

import com.aman.devpulse.JWT.JwtAuthenticationFilter;
import com.aman.devpulse.OAuth2Security.OAuth2SuccessHandler;
import org.modelmapper.ModelMapper;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.servlet.HandlerExceptionResolver;

import java.util.List;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Autowired
    @Qualifier("handlerExceptionResolver")
    private HandlerExceptionResolver handlerExceptionResolver;

    @Value("${FRONTEND_URL:http://localhost:5173}")
    private String frontendUrl;

    @Autowired
    private OAuth2SuccessHandler oAuth2SuccessHandler;
    @Bean
    public ModelMapper modelMapper() {
        return new ModelMapper();
    }

    @Bean
    public PasswordEncoder passwordEncoder()
{
    return  new BCryptPasswordEncoder();
}

     @Bean
     public WebClient webClient()
{
    return WebClient.builder().build();
}

      @Bean
      public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception
      {
         return config.getAuthenticationManager();
      }

    @Bean
    public Jackson2JsonMessageConverter messageConverter()
    {
        return new
                Jackson2JsonMessageConverter();
    }

      @Autowired
      private JwtAuthenticationFilter jwtAuthenticationFilter;

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(List.of(
                "http://localhost:5173",
                "https://devpulse-frontend-theta.vercel.app",
                frontendUrl
        ));
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(List.of("*"));
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .cors(cors->cors.configurationSource(corsConfigurationSource()))
                .csrf(csrf -> csrf.disable()) // Postman se POST requests allow karne ke liye
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/Create/newUser").permitAll()
                        .requestMatchers("/Create/login").permitAll()
                        .requestMatchers("/error").permitAll() // all 401 error ko solve krna ka liya
                        .requestMatchers(("/email/**")).permitAll()
                        .requestMatchers("/rabbit/**").permitAll()
                        .requestMatchers("/checklog/refresh-token").permitAll()
                        .requestMatchers("/checklog/simple-mail").permitAll().requestMatchers("/Create/request-forgot-Password").permitAll()
                        .requestMatchers("/Create/verifyOTP").permitAll()
                        .requestMatchers("/api/trial/check").permitAll()
                        .requestMatchers("/auth/**", "/api/trial/**", "/oauth2/**", "/login/oauth2/**", "/swagger-ui/**", "/v3/api-docs/**", "/actuator/**").permitAll()

                        .requestMatchers("/RequestForApi/**").hasAnyAuthority("ROLE_ADMIN","ROLE_USER")
                        .requestMatchers("/Create/change-password").hasAnyAuthority("ROLE_USER","ROLE_ADMIN")
                        .requestMatchers("/Create/updateProfile").hasAnyAuthority("ROLE_USER","ROLE_ADMIN")
                        .requestMatchers("/Create/getProfile").hasAnyAuthority("ROLE_USER","ROLE_ADMIN")
                        .requestMatchers("/Create/logout").hasAnyAuthority("ROLE_USER","ROLE_ADMIN")
                        .requestMatchers("/checklog/admin/**").hasAuthority("ROLE_ADMIN")
                        .requestMatchers("/checklog/user/**").hasAnyAuthority("ROLE_USER","ROLE_ADMIN")
                        .requestMatchers("/checklog/deleteApi/{apiId}").hasAnyAuthority("ROLE_ADMIN","ROLE_USER")
                        .anyRequest().authenticated()
                )
                .oauth2Login(oauth2->oauth2.successHandler(oAuth2SuccessHandler))
                .exceptionHandling(exception -> exception

                        .authenticationEntryPoint((request, response, ex) ->
                                handlerExceptionResolver.resolveException(
                                        request, response, null, ex
                                )
                        )

                        .accessDeniedHandler((request, response, ex) ->
                                handlerExceptionResolver.resolveException(
                                        request, response, null, ex
                                )
                        )
                )
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
                .httpBasic(basic -> { basic.disable();
                });// Postman mein Basic Auth support ke liye

        return http.build();
    }

}
