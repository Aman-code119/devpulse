package com.aman.devpulse.Controller;

import com.aman.devpulse.DTO.TrialCheckRequestDTO;
import com.aman.devpulse.DTO.TrialCheckResponseDTO;
import com.aman.devpulse.GoodJSONFormat.ApiResponse;
import com.aman.devpulse.service.TrialService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/trial")
public class TrialCheckController {


    @Autowired
    private TrialService trialService;

    @PostMapping("/check")
    public ResponseEntity<ApiResponse<TrialCheckResponseDTO>> trialCheck(@RequestBody TrialCheckRequestDTO requestDto, HttpServletRequest httpRequest)
    {
        // Client ka asli IP nikalne ka safe tareeka
        String ipAddress=httpRequest.getHeader("X-Forwarded-For");

        if(ipAddress==null||ipAddress.isEmpty())
        {
            ipAddress=httpRequest.getRemoteAddr();
        }
        else {
            ipAddress = ipAddress.split(",")[0].trim();
        }
        TrialCheckResponseDTO result=trialService.performTrialCheck(requestDto,ipAddress);


        ApiResponse<TrialCheckResponseDTO> response=new ApiResponse<>(
                true,
                "Trial Check completed",
                result,
                LocalDateTime.now()
        );

        return ResponseEntity.ok(response);
    }
}
