package com.aman.devpulse.Controller;

import com.aman.devpulse.CustomException.UserNotFoundException;
import com.aman.devpulse.DTO.*;
import com.aman.devpulse.GoodJSONFormat.ApiResponse;
import com.aman.devpulse.JWT.AuthenticationService;
import com.aman.devpulse.Repository.UserRepository;
import com.aman.devpulse.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import com.aman.devpulse.Entity.User;

import java.security.Principal;
import java.time.LocalDateTime;

@RestController
@RequestMapping("/Create")
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private AuthenticationService authenticationService;

    @Operation(description = "Create new User")
    @PostMapping("/newUser")
    public ResponseEntity<ApiResponse<LoginResponseDTO>> createUser(@Valid @RequestBody createUserDTO createUserDTO)
    {
        LoginResponseDTO loginResponseDTO=userService.registerUserWithOtp(createUserDTO);

        ApiResponse<LoginResponseDTO> response=new ApiResponse<>(
                true,
                "User Registered Successfully!",
                loginResponseDTO,
                LocalDateTime.now()
        );

        return new ResponseEntity<>(response,HttpStatus.CREATED);
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginDTO request)
    {
        try {
            LoginResponseDTO loginResponseDTO = authenticationService.login(request);
            ApiResponse<LoginResponseDTO> response = new ApiResponse<>(
                    true,
                    "User Login Successfully",
                    loginResponseDTO,
                    LocalDateTime.now()
            );
            return new ResponseEntity<>(response, HttpStatus.ACCEPTED);
        }catch (Exception ex)
        {
            ex.printStackTrace();
            System.out.println("catch execute hui error !.");
            throw ex;
        }
    }


    @PostMapping("/logout")
    public ResponseEntity logout() {
        try {
            userService.logout();

            ApiResponse<ResponseUserDTO> response = new ApiResponse<>(
                    true,
                    "User LOGOUT Successfully!",
                    null,
                    LocalDateTime.now()
            );

            return new ResponseEntity<>(response,HttpStatus.ACCEPTED);
        }catch (Exception ex)
        {
            System.out.println("Something want worng");
            ex.printStackTrace();
            throw ex;
        }
    }

    @PatchMapping("/updateProfile")
    public ResponseEntity updateProfile(@RequestBody UpdateUserProfilerequestDTO request)
    {
        userService.updateUserProfile(request);

        ApiResponse<?> response=new ApiResponse<>(
                true,
                "User Profile Updated Successfully",
                null,
                LocalDateTime.now()
        );

        return new ResponseEntity<>(response,HttpStatus.ACCEPTED);

    }

    @GetMapping("/getProfile")
    public ResponseEntity getProfile()
    {
        userProfileDTO userprofile=userService.getUserProfile();
        ApiResponse<userProfileDTO> response=new ApiResponse<>(
                true,
                "User profile Successfully!",
                userprofile,
                LocalDateTime.now()
        );

        return new ResponseEntity<>(response,HttpStatus.ACCEPTED);
    }

    //ya agar user apn password bhul gya to
    @PostMapping("/request-forgot-Password")
    public ResponseEntity requestResetPassword(passwordResetRequestDTO request)
    {
        userService.generateOtp(request);

        ApiResponse<?> response=new ApiResponse<>(
                true,
                "OTP sends to your registered Email :"+request.getEmail(),
                null,
                LocalDateTime.now()
        );

        return new ResponseEntity<>(response,HttpStatus.ACCEPTED);
    }

    @PostMapping("/verifyOTP")
    public ResponseEntity verifyOtpRequest(@RequestBody verifyOTPRequestDTO request)
    {
        userService.resetPassword(request);

        ApiResponse<?> response=new ApiResponse<>(
                true,
                "OTP verify Successfully & Password Updated Successfully !",
                null,
                LocalDateTime.now()
        );

        return new ResponseEntity<>(response,HttpStatus.ACCEPTED);
    }


    //ya jan work krafa jab user loggin h or password change ka liya bol raha h
    @PostMapping("/change-password")
    public ResponseEntity<ApiResponse<String>> changePassword(
            @RequestBody changePasswordRequestDTO request,
            Principal principal) {
        User user = userRepository.findByEmail(principal.getName())
                .orElseThrow(() -> new UserNotFoundException("User not found"));

        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPassword())) {
            throw new IllegalArgumentException("Current password is incorrect");
        }

        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        user.setMustChangePassword(false); // Ab permanent unlock ho gaya
        userRepository.save(user);

        return ResponseEntity.ok(new ApiResponse<>(
                true,
                "Password updated successfully",
                null,
                LocalDateTime.now()
        ));
    }

    @PostMapping("/send-register-otp")
    public ResponseEntity sendRegsiterOtp(@RequestBody SendRegisterOtpRequestDTO request)
    {

        String dto =userService.sendRegisterOtp(request.getEmail());

        ApiResponse<?> response=new ApiResponse<>(
                true,
                "Send Register OTP successfully!",
                dto,
                LocalDateTime.now()
        );

        return new ResponseEntity<>(response,HttpStatus.ACCEPTED);
    }
}
