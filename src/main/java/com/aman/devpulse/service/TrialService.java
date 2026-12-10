package com.aman.devpulse.service;

import com.aman.devpulse.CustomException.TrialLimitExceededException;
import com.aman.devpulse.DTO.TrialCheckRequestDTO;
import com.aman.devpulse.DTO.TrialCheckResponseDTO;
import com.aman.devpulse.Entity.TrialUsage;
import com.aman.devpulse.Repository.TrialUsageRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class TrialService {

    @Autowired
    private TrialUsageRepository trialUsageRepository;

    @Autowired
    private MonitoringLogService monitoringLogService;


    public TrialCheckResponseDTO performTrialCheck(TrialCheckRequestDTO request,String ipAddress)
    {
        Long used=trialUsageRepository.countByIpAddress(ipAddress);

        if(used>=5)
        {
            throw  new TrialLimitExceededException("Free trial limit (5 checks) reached.Please sign in to continue.");
        }

        ApiCheckResult result = monitoringLogService.executeApiCheck(request.getUrl(), request.getMethod(), request.getHeaders(), request.getRequestBody(), request.getExpectedStatusCode());

        TrialUsage trial=new TrialUsage();

        trial.setIpAddress(ipAddress);
        trial.setTestedUrl(request.getUrl());
        trial.setMethod(request.getMethod());
        trial.setStatus(result.getStatus());
        trial.setStatusCode(result.getStatusCode());
        trial.setResponseTime(result.getResponseTime());
        trial.setReason(result.getReason());
        trial.setSuggestion(result.getSuggestion());
        trial.setCreatedAt(LocalDateTime.now());
        trialUsageRepository.save(trial);

        int checksUsed= (int) (used + 1);

        TrialCheckResponseDTO response=new TrialCheckResponseDTO();
        response.setStatus(result.getStatus());
        response.setStatusCode(result.getStatusCode());
        response.setResponseTime(result.getResponseTime());
        response.setReason(result.getReason());
        response.setSuggestion(result.getSuggestion());
        response.setChecksUsed(checksUsed);
        response.setChecksRemaining(5-checksUsed);
        response.setResponseBody(result.getResponseBody());

        return response;

    }

    public List<TrialUsage> getAllTrialForAdmin()
    {
        return trialUsageRepository.findAllByOrderByCreatedAtDesc();
    }
}
