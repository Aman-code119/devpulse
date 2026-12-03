package com.aman.devpulse.service;

import com.aman.devpulse.CustomException.*;
import com.aman.devpulse.DTO.*;

import static org.mockito.Mockito.*;

import com.aman.devpulse.ENUM.Role;
import com.aman.devpulse.Repository.RefreshTokenRepository;
import com.aman.devpulse.Repository.UserRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import com.aman.devpulse.Entity.User;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.Duration;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
public class UserServiceTest {

    @InjectMocks
    private UserService userService;

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private StringRedisTemplate stringRedisTemplate;

    @Mock
    private EmailService emailService;

    @Mock
    private RefreshTokenRepository refreshTokenRepository;


    @AfterEach
    void cleanup() {

        SecurityContextHolder.clearContext();
    }
    @Test
    void shouldCreateUserSuccessfully() {

        createUserDTO dto = new createUserDTO();

        dto.setName("Aman");

        dto.setEmail("aman@gmail.com");

        dto.setPassword("123456");

        when(userRepository.existsByEmail(
                dto.getEmail()
        )).thenReturn(false);

        when(passwordEncoder.encode(
                dto.getPassword()
        )).thenReturn("encodedPassword");

        User savedUser = new User();

        savedUser.setName("Aman");

        savedUser.setEmail("aman@gmail.com");

        savedUser.setPassword("encodedPassword");

        when(userRepository.save(any(User.class)))
                .thenReturn(savedUser);

        User result = userService.createUser(dto);

        assertNotNull(result);

        assertEquals(
                "Aman",
                result.getName()
        );

        assertEquals(
                "aman@gmail.com",
                result.getEmail()
        );

        verify(userRepository)
                .existsByEmail(
                        dto.getEmail()
                );

        verify(passwordEncoder)
                .encode(
                        dto.getPassword()
                );

        verify(userRepository).save(any(User.class));
    }

    @Test
    void shouldThrowExceptionWhenEmailAlreadyExists() {

        createUserDTO dto = new createUserDTO();

        dto.setEmail("aman@gmail.com");

        when(userRepository.existsByEmail(
                dto.getEmail()
        )).thenReturn(true);

        assertThrows(
                UserAlredyExistsException.class,
                () ->
                        userService.createUser(dto)
        );

        verify(userRepository)
                .existsByEmail(
                        dto.getEmail()
                );

        verify(userRepository, never())
                .save(any());

    }

    @Test
    void shouldEncodePasswordBeforeSaving() {

        createUserDTO dto =
                new createUserDTO();

        dto.setEmail("aman@gmail.com");

        dto.setPassword("secret");

        when(userRepository.existsByEmail(
                dto.getEmail()
        )).thenReturn(false);

        when(passwordEncoder.encode(
                "secret"
        )).thenReturn("encodedSecret");

        userService.createUser(dto);

        verify(passwordEncoder)
                .encode("secret");

    }

    @Test
    void shouldLogoutSuccessfully() {

        User user = new User();

        user.setEmail("aman@gmail.com");

        UserService spyService =
                spy(userService);

        doReturn(user)
                .when(spyService)
                .getCurrentUser();

        spyService.logout();

        verify(refreshTokenRepository)
                .deleteByUser(user);
    }

    @Test
    void shouldThrowExceptionWhenUserNotAuthenticated() {

        UserService spyService =
                spy(userService);

        doThrow(
                new RuntimeException(
                        "User Not Authenticated"
                )
        )
                .when(spyService)
                .getCurrentUser();

        assertThrows(
                RuntimeException.class,
                spyService::logout
        );

        verify(
                refreshTokenRepository,
                never()
        )
                .deleteByUser(any());
    }

    @Test
    void shouldReturnCurrentUser() {

        Authentication auth =
                mock(Authentication.class);

        SecurityContext context =
                mock(SecurityContext.class);

        when(context.getAuthentication())
                .thenReturn(auth);

        SecurityContextHolder
                .setContext(context);

        when(auth.isAuthenticated())
                .thenReturn(true);

        when(auth.getName())
                .thenReturn("aman@gmail.com");

        User user = new User();

        user.setEmail(
                "aman@gmail.com"
        );

        when(userRepository.findByEmail(
                "aman@gmail.com"
        ))
                .thenReturn(
                        Optional.of(user)
                );

        User result =
                userService.getCurrentUser();

        assertNotNull(result);

        assertEquals(
                "aman@gmail.com",
                result.getEmail()
        );
    }

    @Test
    void shouldThrowExceptionWhenAuthenticationNull() {

        SecurityContext context =
                mock(SecurityContext.class);

        when(context.getAuthentication())
                .thenReturn(null);

        SecurityContextHolder
                .setContext(context);

        assertThrows(
                AccessDeniedException.class,
                () ->
                        userService.getCurrentUser()
        );
    }

    @Test
    void shouldThrowExceptionWhenNotAuthenticated() {

        Authentication auth =
                mock(Authentication.class);

        SecurityContext context =
                mock(SecurityContext.class);

        when(context.getAuthentication())
                .thenReturn(auth);

        SecurityContextHolder
                .setContext(context);

        when(auth.isAuthenticated())
                .thenReturn(false);

        assertThrows(
                AccessDeniedException.class,
                () ->
                        userService.getCurrentUser()
        );
    }

    @Test
    void shouldThrowExceptionWhenUserNotFound() {

        Authentication auth =
                mock(Authentication.class);

        SecurityContext context =
                mock(SecurityContext.class);

        when(context.getAuthentication())
                .thenReturn(auth);

        SecurityContextHolder
                .setContext(context);

        when(auth.isAuthenticated())
                .thenReturn(true);

        when(auth.getName())
                .thenReturn(
                        "aman@gmail.com"
                );

        when(userRepository.findByEmail(
                "aman@gmail.com"
        ))
                .thenReturn(
                        Optional.empty()
                );

        assertThrows(
                UserNotFoundException.class,
                () ->
                        userService.getCurrentUser()
        );
    }

    @Test
    void shouldChangePasswordSuccessfully() {

        User currentUser = new User();

        currentUser.setPassword("encodedOldPassword");

        changePasswordRequestDTO request =
                new changePasswordRequestDTO();

        request.setCurrentPassword("oldPassword");

        request.setNewPassword("newPassword");

        request.setConfirmPassword("newPassword");

        UserService spyService =
                spy(userService);

        doReturn(currentUser)
                .when(spyService)
                .getCurrentUser();

        when(passwordEncoder.matches(
                "oldPassword",
                "encodedOldPassword"
        )).thenReturn(true);

        when(passwordEncoder.encode(
                "newPassword"
        )).thenReturn("encodedNewPassword");

        spyService.changePassword(request);

        verify(passwordEncoder)
                .matches(
                        "oldPassword",
                        "encodedOldPassword"
                );

        verify(passwordEncoder)
                .encode("newPassword");

        verify(userRepository)
                .save(currentUser);

        assertEquals(
                "encodedNewPassword",
                currentUser.getPassword()
        );
    }

    @Test
    void shouldThrowExceptionWhenCurrentPasswordWrong() {

        User currentUser = new User();

        currentUser.setPassword(
                "encodedOldPassword"
        );

        changePasswordRequestDTO request =
                new changePasswordRequestDTO();

        request.setCurrentPassword(
                "wrongPassword"
        );

        request.setNewPassword(
                "newPassword"
        );

        request.setConfirmPassword(
                "newPassword"
        );

        UserService spyService =
                spy(userService);

        doReturn(currentUser)
                .when(spyService)
                .getCurrentUser();

        when(passwordEncoder.matches(
                "wrongPassword",
                "encodedOldPassword"
        )).thenReturn(false);

        assertThrows(
                IncorrectPasswordException.class,
                () ->
                        spyService.changePassword(request)
        );

        verify(userRepository, never())
                .save(any(User.class));
    }

    @Test
    void shouldThrowExceptionWhenPasswordsDoNotMatch() {

        User currentUser = new User();

        currentUser.setPassword(
                "encodedOldPassword"
        );

        changePasswordRequestDTO request =
                new changePasswordRequestDTO();

        request.setCurrentPassword(
                "oldPassword"
        );

        request.setNewPassword(
                "newPassword"
        );

        request.setConfirmPassword(
                "differentPassword"
        );

        UserService spyService =
                spy(userService);

        doReturn(currentUser)
                .when(spyService)
                .getCurrentUser();

        when(passwordEncoder.matches(
                "oldPassword",
                "encodedOldPassword"
        )).thenReturn(true);

        assertThrows(
                IncorrectPasswordException.class,
                () ->
                        spyService.changePassword(request)
        );

        verify(userRepository, never())
                .save(any(User.class));
    }

    @Test
    void shouldEncodePasswordBeforeSave() {

        User currentUser = new User();

        currentUser.setPassword(
                "encodedOldPassword"
        );

        changePasswordRequestDTO request =
                new changePasswordRequestDTO();

        request.setCurrentPassword(
                "oldPassword"
        );

        request.setNewPassword(
                "newPassword"
        );

        request.setConfirmPassword(
                "newPassword"
        );

        UserService spyService =
                spy(userService);

        doReturn(currentUser)
                .when(spyService)
                .getCurrentUser();

        when(passwordEncoder.matches(
                anyString(),
                anyString()
        )).thenReturn(true);

        when(passwordEncoder.encode(
                "newPassword"
        )).thenReturn(
                "encodedNewPassword"
        );

        spyService.changePassword(request);

        verify(passwordEncoder)
                .encode("newPassword");
    }

    @Test
    void shouldReturnUserProfile() {

        User user = new User();

        user.setId(1L);
        user.setName("Aman");
        user.setEmail("aman@gmail.com");

        user.setRole(Role.USER);

        user.setProfileUrl("profile.jpg");

        UserService spyService =
                spy(userService);

        doReturn(user)
                .when(spyService)
                .getCurrentUser();

        userProfileDTO result =
                spyService.getUserProfile();

        assertNotNull(result);

        assertEquals(
                "Aman",
                result.getName()
        );

        assertEquals(
                "aman@gmail.com",
                result.getEmail()
        );
    }

    @Test
    void shouldThrowExceptionWhenUserNotFoundInProfile() {

        UserService spyService =
                spy(userService);

        doThrow(
                new UserNotFoundException(
                        "User Not Found"
                )
        )
                .when(spyService)
                .getCurrentUser();

        assertThrows(
                UserNotFoundException.class,
                spyService::getUserProfile
        );
    }

    @Test
    void shouldUpdateUserName() {

        User user = new User();

        UpdateUserProfilerequestDTO dto =
                new UpdateUserProfilerequestDTO();

        dto.setName("Aman Kumar");

        UserService spyService =
                spy(userService);

        doReturn(user)
                .when(spyService)
                .getCurrentUser();

        spyService.updateUserProfile(dto);

        assertEquals(
                "Aman Kumar",
                user.getName()
        );

        verify(userRepository)
                .save(user);
    }

    @Test
    void shouldUpdateProfileImage() {

        User user = new User();

        UpdateUserProfilerequestDTO dto =
                new UpdateUserProfilerequestDTO();

        dto.setProfileImageUrl(
                "profile.jpg"
        );

        UserService spyService =
                spy(userService);

        doReturn(user)
                .when(spyService)
                .getCurrentUser();

        spyService.updateUserProfile(dto);

        assertEquals(
                "profile.jpg",
                user.getProfileUrl()
        );

        verify(userRepository)
                .save(user);
    }

    @Test
    void shouldUpdateNameAndProfileImage() {

        User user = new User();

        UpdateUserProfilerequestDTO dto =
                new UpdateUserProfilerequestDTO();

        dto.setName("Aman");

        dto.setProfileImageUrl(
                "image.jpg"
        );

        UserService spyService =
                spy(userService);

        doReturn(user)
                .when(spyService)
                .getCurrentUser();

        spyService.updateUserProfile(dto);

        assertEquals(
                "Aman",
                user.getName()
        );

        assertEquals(
                "image.jpg",
                user.getProfileUrl()
        );

        verify(userRepository)
                .save(user);
    }

    @Test
    void shouldThrowExceptionWhenUpdatingUnknownUser() {

        UpdateUserProfilerequestDTO dto =
                new UpdateUserProfilerequestDTO();

        UserService spyService =
                spy(userService);

        doThrow(
                new UserNotFoundException(
                        "User Not Found"
                )
        )
                .when(spyService)
                .getCurrentUser();

        assertThrows(
                UserNotFoundException.class,
                () ->
                        spyService.updateUserProfile(dto)
        );
    }

    @Test
    void shouldGenerateOtpSuccessfully() {

        passwordResetRequestDTO request =
                new passwordResetRequestDTO();

        request.setEmail(
                "aman@gmail.com"
        );

        User user = new User();

        user.setEmail(
                "aman@gmail.com"
        );

        when(userRepository.findByEmail(
                "aman@gmail.com"
        )).thenReturn(
                Optional.of(user)
        );

        ValueOperations<String,String> valueOperations =
                mock(ValueOperations.class);

        when(
                stringRedisTemplate
                        .opsForValue()
        ).thenReturn(valueOperations);

        userService.generateOtp(request);

        verify(userRepository)
                .findByEmail(
                        "aman@gmail.com"
                );

        verify(valueOperations)
                .set(
                        eq("aman@gmail.com"),
                        anyString(),
                        eq(Duration.ofMinutes(2))
                );

        verify(emailService)
                .sendOTPMail(
                        eq("aman@gmail.com"),
                        anyString()
                );
    }

    @Test
    void shouldThrowExceptionWhenUserNotFoundForOtp() {

        passwordResetRequestDTO request =
                new passwordResetRequestDTO();

        request.setEmail(
                "aman@gmail.com"
        );

        when(userRepository.findByEmail(
                "aman@gmail.com"
        )).thenReturn(
                Optional.empty()
        );

        assertThrows(
                UserNotFoundException.class,
                () ->
                        userService.generateOtp(
                                request
                        )
        );

        verify(emailService, never())
                .sendOTPMail(
                        anyString(),
                        anyString()
                );
    }

    @Test
    void shouldResetPasswordSuccessfully() {

        verifyOTPRequestDTO request =
                new verifyOTPRequestDTO();

        request.setEmail(
                "aman@gmail.com"
        );

        request.setOtp(
                "123456"
        );

        request.setNewPassword(
                "newPassword"
        );

        ValueOperations<String,String> valueOperations =
                mock(ValueOperations.class);

        when(
                stringRedisTemplate
                        .opsForValue()
        ).thenReturn(valueOperations);

        when(valueOperations.get(
                "aman@gmail.com"
        )).thenReturn(
                "123456"
        );

        User user = new User();

        user.setEmail(
                "aman@gmail.com"
        );

        when(userRepository.findByEmail(
                "aman@gmail.com"
        )).thenReturn(
                Optional.of(user)
        );

        when(passwordEncoder.encode(
                "newPassword"
        )).thenReturn(
                "encodedPassword"
        );

        userService.resetPassword(
                request
        );

        verify(userRepository)
                .save(user);

        verify(stringRedisTemplate)
                .delete("aman@gmail.com");

        assertEquals(
                "encodedPassword",
                user.getPassword()
        );
    }

    @Test
    void shouldThrowExceptionWhenOtpExpired() {

        verifyOTPRequestDTO request =
                new verifyOTPRequestDTO();

        request.setEmail(
                "aman@gmail.com"
        );

        ValueOperations<String,String> valueOperations =
                mock(ValueOperations.class);

        when(
                stringRedisTemplate
                        .opsForValue()
        ).thenReturn(valueOperations);

        when(
                valueOperations.get(
                        "aman@gmail.com"
                )
        ).thenReturn(null);

        assertThrows(
                InvalidOTPException.class,
                () ->
                        userService.resetPassword(
                                request
                        )
        );
    }

    @Test
    void shouldThrowExceptionWhenOtpInvalid() {

        verifyOTPRequestDTO request =
                new verifyOTPRequestDTO();

        request.setEmail(
                "aman@gmail.com"
        );

        request.setOtp(
                "999999"
        );

        ValueOperations<String,String> valueOperations =
                mock(ValueOperations.class);

        when(
                stringRedisTemplate
                        .opsForValue()
        ).thenReturn(valueOperations);

        when(
                valueOperations.get(
                        "aman@gmail.com"
                )
        ).thenReturn(
                "123456"
        );

        assertThrows(
                InvalidOTPException.class,
                () ->
                        userService.resetPassword(
                                request
                        )
        );
    }

    @Test
    void shouldThrowExceptionWhenUserNotFoundWhileResettingPassword() {

        verifyOTPRequestDTO request =
                new verifyOTPRequestDTO();

        request.setEmail(
                "aman@gmail.com"
        );

        request.setOtp(
                "123456"
        );

        ValueOperations<String,String> valueOperations =
                mock(ValueOperations.class);

        when(
                stringRedisTemplate
                        .opsForValue()
        ).thenReturn(valueOperations);

        when(
                valueOperations.get(
                        "aman@gmail.com"
                )
        ).thenReturn(
                "123456"
        );

        when(
                userRepository.findByEmail(
                        "aman@gmail.com"
                )
        ).thenReturn(
                Optional.empty()
        );

        assertThrows(
                UserNotFoundException.class,
                () ->
                        userService.resetPassword(
                                request
                        )
        );
    }
}
