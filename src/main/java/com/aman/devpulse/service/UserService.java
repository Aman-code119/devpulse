package com.aman.devpulse.service;

import com.aman.devpulse.CustomException.*;
import com.aman.devpulse.DTO.*;
import com.aman.devpulse.ENUM.Role;
import com.aman.devpulse.ENUM.UserStatus;
import com.aman.devpulse.Entity.MonitoringApi;
import com.aman.devpulse.Repository.MonitoringApiRepository;
import com.aman.devpulse.Repository.MonitoringLogRepository;
import com.aman.devpulse.Repository.RefreshTokenRepository;
import com.aman.devpulse.Repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import com.aman.devpulse.Entity.User;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
@RequiredArgsConstructor
@Service
public class UserService {


    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private MonitoringApiRepository monitoringApiRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @Autowired
    private EmailService emailService;

    @Autowired
    private RefreshTokenRepository refreshTokenRepository;


    public User createUser(createUserDTO createUserDTO) {
        if (userRepository.existsByEmail(createUserDTO.getEmail())) {
            throw new UserAlredyExistsException("Email is already exists!");
        }

        User user = new User();

        user.setName(createUserDTO.getName());
        user.setEmail(createUserDTO.getEmail());
        user.setPassword(passwordEncoder.encode(createUserDTO.getPassword()));
        user.setCreatedAt(LocalDateTime.now());
        user.setUserStatus(UserStatus.ACTIVATE);
        user.setRole(Role.USER);

        return userRepository.save(user);
    }

    @Transactional
    public void logout() {
        User currentUser = getCurrentUser();
        refreshTokenRepository.deleteByUser(currentUser);
    }

    //helper method
    public User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated() || authentication instanceof AnonymousAuthenticationToken)
            throw new AccessDeniedException("User Not Authenticated");

        String email = authentication.getName();

        return userRepository.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException("User Not Found"));
    }

    public userProfileDTO getUserProfile() {

        User currentUser=getCurrentUser();

        userProfileDTO userProfile = new userProfileDTO();

        userProfile.setId(getCurrentUser().getId());
        userProfile.setName(currentUser.getName());
        userProfile.setEmail(currentUser.getEmail());
        userProfile.setRole(currentUser.getRole().toString());
        userProfile.setCreatedAt(currentUser.getCreatedAt());
        userProfile.setProfileImageUrl(currentUser.getProfileUrl());

        return userProfile;
    }

    public void updateUserProfile(UpdateUserProfilerequestDTO request) {

        User currentUser=getCurrentUser();

        if (request.getName() != null)
            currentUser.setName(request.getName());

        if (request.getProfileImageUrl() != null)
            currentUser.setProfileUrl(request.getProfileImageUrl());

        userRepository.save(currentUser);
    }

    public void generateOtp(passwordResetRequestDTO request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new UserNotFoundException("User Not found  with email : " + request.getEmail()));

        String otp = String.valueOf(ThreadLocalRandom.current().nextInt(100000, 999999));

        stringRedisTemplate.opsForValue().set(user.getEmail(), otp, Duration.ofMinutes(2));

        emailService.sendOTPMail(user.getEmail(), otp);
    }

    public void resetPassword(verifyOTPRequestDTO request)
    {
        String storedOtp=stringRedisTemplate.opsForValue().get(request.getEmail());

        if(storedOtp==null)
        {
            throw new InvalidOTPException("OTP Expired try again!");
        }
        if(!storedOtp.equals(request.getOtp()))
        {
            throw new InvalidOTPException("Invalid OTP");
        }

        User user=userRepository.findByEmail(request.getEmail())
                .orElseThrow(()->new UserNotFoundException("User Not Found with email : "+request.getEmail()));

        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
        stringRedisTemplate.delete(request.getEmail());
    }

    public void changePassword(changePasswordRequestDTO request) {
        User currentUser=getCurrentUser();

        if(!passwordEncoder.matches(request.getCurrentPassword(),currentUser.getPassword()))
        {
            throw new IncorrectPasswordException("Current password is Incorrect");
        }

        if(!request.getNewPassword().equals(request.getConfirmPassword()))
        {
            throw new IncorrectPasswordException("Password does not Match");
        }
        currentUser.setPassword(passwordEncoder.encode(request.getNewPassword()));

        userRepository.save(currentUser);
    }

    public List<MonitoringApiResponseDTO> getUserApis(String email) {

        User user=userRepository.findByEmail(email)
                .orElseThrow(()->new UserNotFoundException("User not Found"));

        List<MonitoringApi> apis=monitoringApiRepository.findByUser(user);

                return apis.stream()
                .map(api -> modelMapper.map(api, MonitoringApiResponseDTO.class))
                .toList();
    }
}