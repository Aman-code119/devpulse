package com.aman.devpulse.Controller;

import com.aman.devpulse.DTO.RequestMonitoringApiDTO;
import com.aman.devpulse.DTO.ResponseMonitoringApiDTO;
import com.aman.devpulse.Entity.MonitoringApi;
import com.aman.devpulse.GoodJSONFormat.ApiResponse;
import com.aman.devpulse.Service.MonitoringApiService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/RequestForApi")
public class RequestMonitoringApiController {

    @Autowired
    private MonitoringApiService monitoringApiService;

    @Autowired
    private ModelMapper modelMapper;


    @PostMapping("/user/addApi")
    public ResponseEntity addApi(@Valid @RequestBody RequestMonitoringApiDTO requestDTO)
    {
        MonitoringApi savedMonitor=monitoringApiService.addApi(requestDTO);

        //ek line ma entity ka data DTO ma automatic map ho gya
        ResponseMonitoringApiDTO responseDTO=modelMapper.map(savedMonitor, ResponseMonitoringApiDTO.class);

        ApiResponse<ResponseMonitoringApiDTO> response=new ApiResponse<>(
                true,
                "api hit Successfully",
                responseDTO,
                LocalDateTime.now()
        );
        return ResponseEntity.ok(response);
    }

    @Operation(description = "Manually API ko Active / Inactive set krna")
    @PatchMapping("/user/{ApiId}/status")
    public ResponseEntity deactivateApi(@PathVariable Long ApiId,@RequestParam Boolean status)
    {
        MonitoringApi saveStatus=monitoringApiService.deactivate(ApiId,status);
        ApiResponse<Boolean> response=new ApiResponse<>(
                true,
                "Api status update successfully",
                saveStatus.getIsActive(),
                LocalDateTime.now()
        );
        return ResponseEntity.ok(response);
    }

}
