package com.aman.devpulse.service;

import com.aman.devpulse.CustomException.AccessDeniedException;
import com.aman.devpulse.CustomException.ApiIdNotFoundException;
import com.aman.devpulse.CustomException.UserNotFoundException;
import com.aman.devpulse.DTO.MonitoringApiRequestDTO;
import com.aman.devpulse.ENUM.ApiStatus;
import com.aman.devpulse.Entity.MonitoringApi;
import com.aman.devpulse.Entity.User;
import com.aman.devpulse.Repository.MonitoringApiRepository;
import com.aman.devpulse.Repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;

@Service
public class MonitoringApiService {

    @Autowired
    private MonitoringApiRepository monitoringApiRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;


//    @CacheEvict(value = {"userDashboard", "adminDashboard"}, allEntries = true)
    public MonitoringApi addApi(MonitoringApiRequestDTO monitoringApiDTO) {
        User user = getCurrentUser();

        MonitoringApi api = new MonitoringApi();

        api.setApiName(monitoringApiDTO.getApiName());
        api.setUrl(monitoringApiDTO.getUrl());
        api.setMethod(monitoringApiDTO.getMethod());
        api.setMonitorInterval(monitoringApiDTO.getMonitoringInterval());

        //BLACK-BOX ka liya new fields
        if(monitoringApiDTO.getHeaders()!=null&&!monitoringApiDTO.getHeaders().isEmpty())
        {
            try
            {
                String headerJson=objectMapper.writeValueAsString(monitoringApiDTO.getHeaders());
                api.setHeaderJson(headerJson);
            }
            catch (Exception ex)
            {
                throw new RuntimeException("Invalid header format :"+ex.getMessage());
            }
        }
        api.setRequestBody(monitoringApiDTO.getRequestBody());
        Integer expectedCode = (monitoringApiDTO.getExpectedStatusCode() != null
                && monitoringApiDTO.getExpectedStatusCode() > 0)
                ? monitoringApiDTO.getExpectedStatusCode()
                : null;
        api.setExpectedStatusCode(expectedCode);

        api.setIsActive(true);
        api.setCreatedAt(LocalDateTime.now());
        api.setCurrentStatus(ApiStatus.UNKNOWN);
        api.setUser(user);
        return monitoringApiRepository.save(api);
    }

    public MonitoringApi deactivate(Long apiId, Boolean status) {

        validateOwnership(apiId);
        MonitoringApi api = monitoringApiRepository.findById(apiId)
                .orElseThrow(() -> new ApiIdNotFoundException("This Api Id NOT Found"));

        api.setIsActive(status);
        return monitoringApiRepository.save(api);
    }

    //helper method
    public User getCurrentUser() {
        String email =
                SecurityContextHolder
                        .getContext()
                        .getAuthentication()
                        .getName();

        return userRepository.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException("User Not Found"));
    }

    // helper method
    public MonitoringApi validateOwnership(Long apiId) {

        MonitoringApi api = monitoringApiRepository.findById(apiId)
                .orElseThrow(() -> new ApiIdNotFoundException("Api Not Found"));


        User currentUser = getCurrentUser();
        if (!api.getUser().getId().equals(currentUser.getId())) {
            throw new AccessDeniedException("Access Denied !");
        }
        return api;
    }
}