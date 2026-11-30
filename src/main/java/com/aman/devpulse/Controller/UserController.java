package com.aman.devpulse.Controller;

import com.aman.devpulse.DTO.LoginDTO;
import com.aman.devpulse.DTO.LoginResponseDTO;
import com.aman.devpulse.DTO.ResponseUserDTO;
import com.aman.devpulse.DTO.createUserDTO;
import com.aman.devpulse.GoodJSONFormat.ApiResponse;
import com.aman.devpulse.JWT.AuthenticationService;
import com.aman.devpulse.Service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.aman.devpulse.Entity.User;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/CreateUser")
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private AuthenticationService authenticationService;

    @Operation(description = "Create new User")
    @PostMapping("/newUser")
    public ResponseEntity createUser(@Valid @RequestBody createUserDTO createuserDTO)
    {
        User savedUser=userService.createUser(createuserDTO);
        ResponseUserDTO userResponsedto=modelMapper.map(savedUser, ResponseUserDTO.class);


        //ek acha JSON format ka liya
        ApiResponse<ResponseUserDTO> response=new ApiResponse<>(
                true,
                "User Registered Successfully!",
                userResponsedto,
                LocalDateTime.now()
        );
        return new ResponseEntity<>(response, HttpStatus.CREATED);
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


    @PostMapping("/user/logout")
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
}
