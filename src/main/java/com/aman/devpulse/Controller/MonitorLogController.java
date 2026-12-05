package com.aman.devpulse.Controller;

import com.aman.devpulse.DTO.*;
import com.aman.devpulse.ENUM.AlertStatus;
import com.aman.devpulse.ENUM.UserStatus;
import com.aman.devpulse.Entity.MonitoringApi;
import com.aman.devpulse.Entity.TrialUsage;
import com.aman.devpulse.GoodJSONFormat.ApiResponse;
import com.aman.devpulse.JWT.RefreshTokenService;
import com.aman.devpulse.service.MonitoringLogService;
import com.aman.devpulse.service.TrialService;
import com.aman.devpulse.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.mail.MailSender;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/checklog")
public class MonitorLogController {


    @Autowired
    private TrialService trialService;

    @Autowired
    private UserService userService;

    @Autowired
    private RefreshTokenService refreshTokenService;

    @Autowired
    private MonitoringLogService monitoringLogService;

    @Autowired
    private ModelMapper modelMapper;

    @Operation(summary = "List of all logs ko monitor krna")
    @GetMapping("/user/monitorlog/{ApiId}")
    public ResponseEntity historyLog(@PathVariable Long ApiId)
    {
        List<MonitoringLogResponseDTO> logs=monitoringLogService.historyLog(ApiId);

        ApiResponse<List<MonitoringLogResponseDTO>> response=new ApiResponse<>(
                true,
                "History Fetch successfully!",
                logs,
                LocalDateTime.now()
                );
        return ResponseEntity.ok(response);
    }


    @Operation(summary = "current monitoring log dakhna")
    @GetMapping("/user/current-monitoring/{ApiId}")
    public ResponseEntity liveLog(@PathVariable Long ApiId)
    {
        MonitoringLogResponseDTO response=monitoringLogService.getCurrentLog(ApiId);

        ApiResponse<MonitoringLogResponseDTO> savedResponse=new ApiResponse<>(
                true,
                "Current Log",
                response,
                LocalDateTime.now()
        );
        return ResponseEntity
                .ok(savedResponse);
    }

    @Operation(summary = "User apna Dashboard dakhta h")
    @GetMapping("/user/dashboard")
    public ResponseEntity dashboard()
    {
        UserDashboardDTO dashboardDTO=monitoringLogService.userDashboard();
        ApiResponse<UserDashboardDTO> response=new ApiResponse<>(
                true,
                "UserDashboard Details",
                dashboardDTO,
                LocalDateTime.now()
        );
        return ResponseEntity.ok(response);
    }

    @Operation(description = "All OPEN status ki api ko dakhna")
    @GetMapping("/user/getAlerts/{status}")
    public ResponseEntity openAlerts(@RequestParam AlertStatus status)
    {
       List<AlertsResponseDTO> responseAlertsDTOS =monitoringLogService.getAlertsByStatus(status);
       ApiResponse<List<AlertsResponseDTO>> response=new ApiResponse<>(
               true,
               "Alerts Fetch Successfully !",
               responseAlertsDTOS,
               LocalDateTime.now()
       );
       return  ResponseEntity.ok(response);
    }

    @PatchMapping("/user/updateApi/{apiId}")
    public ResponseEntity updateApi(@PathVariable Long apiId, @RequestBody ApiUpdateDTO apiUpdateDTO)
    {
        MonitoringApi updateData=monitoringLogService.updateApi(apiId,apiUpdateDTO);

        ApiUpdateDTO saveMonitor= modelMapper.map(updateData,ApiUpdateDTO.class);

        ApiResponse<ApiUpdateDTO> response=new ApiResponse<>(
                true,
                "Data Update Successfully!",
                saveMonitor,
                LocalDateTime.now()
        );
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/deleteApi/{apiId}")
    public ResponseEntity deleteApi(@PathVariable Long apiId)
    {
        monitoringLogService.deleteApi(apiId);
        ApiResponse<?> response=new ApiResponse<>(
                true,
                "Api Delete Successfully!",
                null,
                LocalDateTime.now()
        );
        return ResponseEntity.ok(response);
    }


    //ADMIN API
    @GetMapping("/admin/getAllUsers")
    public ResponseEntity getAllUsers()
    {
        List<getAllUserDTO> responseDTO=monitoringLogService.getAllUsers();

        ApiResponse<List<getAllUserDTO>> response=new ApiResponse<>(
                true,
                "All User Fetch Successfully !",
                responseDTO,
                LocalDateTime.now()
        );
        return ResponseEntity.ok(response);
    }


    //ADMIN API
    @GetMapping("/admin/userDetail/{userId}")
    public ResponseEntity getUserDetailByUserId(@PathVariable Long userId)
    {
        UserDetailsDTO adminUserDeatilsDTO=monitoringLogService.getUserDetailByUserId(userId);

        ApiResponse<UserDetailsDTO> response=new ApiResponse<>(
                true,
                "User Detail Fetch Successfully!",
                adminUserDeatilsDTO,
                LocalDateTime.now()
        );

        return ResponseEntity.ok(response);
    }

    //ADMIN API
    @GetMapping("/admin/dashboard")
    public ResponseEntity adminDashboard()
    {
        AdminDashboardDTO response=monitoringLogService.adminDashboard();

        ApiResponse<AdminDashboardDTO> dto=new ApiResponse<>(
                true,
                "Admin Dashboard Fetch Successfully",
                response,
                LocalDateTime.now()
        );

        return ResponseEntity.ok(dto);
    }

    //ADMIN API
   @PatchMapping("/admin/userStatus/{userId}/{status}")
    public ResponseEntity userStatus(@PathVariable Long userId, @RequestParam UserStatus status)
   {
       monitoringLogService.userStatus(userId,status);
       ApiResponse<?> response=new ApiResponse<>(
               true,
               "User Status update By: " + status,
               null,
               LocalDateTime.now()
       );

       return ResponseEntity.ok(response);
   }

   @PostMapping("/refresh-token")
    public ResponseEntity<?> refreshToken(@RequestBody RefreshTokenRequestDTO request)
   {
       String accessToken= refreshTokenService.refreshAccessToken(request.getRefreshToken());

       RefreshTokenResponseDTO response=new RefreshTokenResponseDTO();
       response.setAccessToken(accessToken);

       return ResponseEntity.ok(response);
   }

   @GetMapping("/user/apis")
    public ResponseEntity<ApiResponse<List<MonitoringApiResponseDTO>>> getUserApis(Authentication authentication)
   {
       String email= authentication.getName();

       List<MonitoringApiResponseDTO> apis=userService.getUserApis(email);

       ApiResponse<List<MonitoringApiResponseDTO>> response=new ApiResponse<>(
               true,
               "User APIs fetched successfully",
               apis,
               LocalDateTime.now()
       );

       return ResponseEntity.ok(response);
   }

   @GetMapping("/admin/trials")
    public List<TrialUsage> getAllTrials()
   {
       return trialService.getAllTrialForAdmin();
   }
}
