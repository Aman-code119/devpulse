package com.aman.devpulse.service;

import com.aman.devpulse.CustomException.ApiIdNotFoundException;
import com.aman.devpulse.CustomException.UserNotFoundException;
import com.aman.devpulse.DTO.*;
import com.aman.devpulse.ENUM.*;
import com.aman.devpulse.Entity.Alert;
import com.aman.devpulse.Entity.MonitoringApi;
import com.aman.devpulse.Entity.MonitoringLog;
import com.aman.devpulse.Entity.User;
import com.aman.devpulse.Repository.AlertRepository;
import com.aman.devpulse.Repository.MonitoringApiRepository;
import com.aman.devpulse.Repository.MonitoringLogRepository;
import com.aman.devpulse.Repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.reactive.function.client.WebClient;
import com.aman.devpulse.CustomException.AccessDeniedException;
import org.springframework.web.reactive.function.client.WebClientRequestException;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

@Service
public class MonitoringLogService {


    @Autowired
    private RabbitMQProducerService rabbitMQProducerService;

    @Autowired
    private MonitoringLogRepository monitoringLogRepository;

    @Autowired
    private MonitoringApiRepository monitoringApiRepository;

    @Autowired
    private AlertRepository alertRepository;


    @Autowired
    private UserRepository userRepository;

    @Autowired
    private WebClient webClient;

    @Autowired
    private StatusSuggestionService suggestionService;

    public MonitoringLog monitoringLog(Long apiId)
    {
        MonitoringApi api = monitoringApiRepository.findById(apiId)
                .orElseThrow(() -> new ApiIdNotFoundException("This API Id Not Exist"));


        //call helper method for check apis
        ApiCheckResult result=executeApiCheck(api.getUrl(),api.getMethod());

        int statusCode= result.getStatusCode();
        Long responseTime= result.getResponseTime();

        // for UP Case
        if(result.getStatus()==ApiStatus.UP)
        {
            api.setCurrentStatus(ApiStatus.UP);
            monitoringApiRepository.save(api);

            Alert exist=alertRepository.findByApiAndStatus(api,AlertStatus.OPEN);
            if(exist!=null)
            {
                exist.setStatus(AlertStatus.RESOLVED);
                alertRepository.save(exist);

                //yaha par rabbitmq resolve mail bhej raha ha queue ma
                rabbitMQProducerService.sendMessage(new EmailMessageDTO(api.getId(),statusCode,"UP"));
            }
            return saveLog(api,statusCode,responseTime,ApiStatus.UP);
        }

        // for DOWN Case
        handleDownAlert(api,statusCode);
        return saveLog(api,statusCode,responseTime,ApiStatus.DOWN);
    }

    // helper method Alerts
    public void handleDownAlert(MonitoringApi api,int statusCode)
    {
        api.setCurrentStatus(ApiStatus.DOWN);
        monitoringApiRepository.save(api);

        Alert exist=alertRepository.findByApiAndStatus(api,AlertStatus.OPEN);

        if(exist==null)
        {
            Alert alert=new Alert();
            alert.setStatus(AlertStatus.OPEN);
            alert.setApi(api);
            alert.setCreatedAt(LocalDateTime.now());
            alert.setMessage(api.getApiName()+" API is DOWN with statusCode :"+statusCode);
            alertRepository.save(alert);

            //yaha par rabbitmq email bhej raha h queue ma
            rabbitMQProducerService.sendMessage(
                    new EmailMessageDTO(
                            api.getId(),
                            statusCode,
                            "DOWN"
                    )
            );
        }
    }

    //helper method Log save
    public MonitoringLog saveLog(MonitoringApi api,int statusCode,Long responseTime,ApiStatus status)
    {
        MonitoringLog log=new MonitoringLog();
        log.setStatusCode(statusCode);
        log.setResponseTime(responseTime);
        log.setCreatedAt(LocalDateTime.now());
        log.setStatus(status);
        log.setApi(api);
        System.out.println("Monitoring api : "+api.getApiName() + "status code :"+ statusCode);
        return monitoringLogRepository.save(log);
    }

    public void monitorAllLogs() {
        List<MonitoringApi> apis = monitoringApiRepository.findByIsActiveTrue();
        System.out.println(
                "Total APIs = " +
                        apis.size()
        );
        for (MonitoringApi api : apis) {

            try {
                System.out.println(
                        "Running for API : "
                                + api.getId()
                );
                monitoringLog(api.getId());
            }catch (Exception ex)
            {
                ex.printStackTrace();
            }
        }
    }

    public List<MonitoringLogResponseDTO> historyLog(Long apiId){
        validateOwnership(apiId);

        List<MonitoringLog> historylog=monitoringLogRepository.findByApiId(apiId);

        List<MonitoringLogResponseDTO> response=historylog.stream()
                .map(log->{
                    StatusSuggestionDTO dto=suggestionService.getInsight(log.getStatusCode());
                    MonitoringLogResponseDTO responseDto=new MonitoringLogResponseDTO();

                    responseDto.setId(log.getId());
                    responseDto.setStatus(log.getStatus());
                    responseDto.setStatusCode(log.getStatusCode());
                    responseDto.setResponseTime(log.getResponseTime());
                    responseDto.setCreatedAt(log.getCreatedAt());
                    responseDto.setReason(dto.getReason());
                    responseDto.setSuggestion(dto.getSuggestion());
                    return responseDto;
                })
                .toList();

        return response;
    }

    public MonitoringLogResponseDTO getCurrentLog(Long apiId) {

        validateOwnership(apiId);

        MonitoringLog currentlog=monitoringLogRepository.findTopByApiIdOrderByCreatedAtDesc(apiId);

        StatusSuggestionDTO dto=suggestionService.getInsight(currentlog.getStatusCode());

        MonitoringLogResponseDTO responseDto=new MonitoringLogResponseDTO();

        responseDto.setId(currentlog.getId());
        responseDto.setStatus(currentlog.getStatus());
        responseDto.setStatusCode(currentlog.getStatusCode());
        responseDto.setResponseTime(currentlog.getResponseTime());
        responseDto.setCreatedAt(currentlog.getCreatedAt());
        responseDto.setReason(dto.getReason());
        responseDto.setSuggestion(dto.getSuggestion());

        return responseDto;
    }


//    @Cacheable("userDashboard")
    public UserDashboardDTO userDashboard() {

        System.out.println("USER DASHBOARD DB HIT");
        User currentUser=getCurrentUser();

        // ab current user sa UserId nikli
        Long userId= currentUser.getId();

        Long totalApis=monitoringApiRepository.countByUserId(userId);
        Long statusTrue=monitoringApiRepository.countByUserIdAndIsActive(userId,true);
        Long statusFalse=monitoringApiRepository.countByUserIdAndIsActive(userId,false);
        Long totalAlerts=alertRepository.countByApiUserId(userId);
        Long totalStatusOpen=alertRepository.countByApiUserIdAndStatus(userId,AlertStatus.OPEN);
        Long totalStatusResolve=alertRepository.countByApiUserIdAndStatus(userId,AlertStatus.RESOLVED);
        Long upApis= monitoringApiRepository
                        .countByUserIdAndCurrentStatus(
                                userId,
                                ApiStatus.UP
                        );

        Long downApis= monitoringApiRepository
                        .countByUserIdAndCurrentStatus(
                                userId,
                                ApiStatus.DOWN
                        );

        UserDashboardDTO dashbordDTO=new UserDashboardDTO();

        dashbordDTO.setTotalApis(totalApis);
        dashbordDTO.setInActiveApis(statusFalse);
        dashbordDTO.setActiveApis(statusTrue);
        dashbordDTO.setTotalAlerts(totalAlerts);
        dashbordDTO.setOpenAlerts(totalStatusOpen);
        dashbordDTO.setResolvedAlerts(totalStatusResolve);
        dashbordDTO.setUpApis(upApis);
        dashbordDTO.setDownApis(downApis);
        return dashbordDTO;
    }

    // helper method
    private MonitoringApi validateOwnership(Long apiId) {

        MonitoringApi api=monitoringApiRepository.findById(apiId)
                .orElseThrow(()->new ApiIdNotFoundException("Api Not Found"));


        User currentUser=getCurrentUser();

        if(currentUser==null)
            throw new AccessDeniedException("User Not Authenticated");

        if(api.getUser()==null||api.getUser().getId()==null)
            throw new IllegalStateException("API has no valid owner");

        if(currentUser.getId()==null)
            throw new IllegalStateException("Current User ID is missing");


        if(!Objects.equals(api.getUser().getId(),currentUser.getId()))
            throw new AccessDeniedException("Access Denied !");

        return api;
    }

    //helper method
    public User getCurrentUser()
    {
        Authentication authentication=SecurityContextHolder.getContext().getAuthentication();

        if(authentication==null||!authentication.isAuthenticated()||authentication instanceof AnonymousAuthenticationToken)
            throw new AccessDeniedException("User Not Authenticated");

        String email =authentication.getName();

        return userRepository.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException("User Not Found"));
    }

    public List<AlertsResponseDTO> getAlertsByStatus(AlertStatus status) {

        User currentUser=getCurrentUser();
        List<Alert> alerts=alertRepository.findByApiUserIdAndStatus(currentUser.getId(),status);

        List<AlertsResponseDTO> openAlertsDTO=alerts.stream()
               .map(alert -> {
                   AlertsResponseDTO response=new AlertsResponseDTO();
                   response.setAlertId(alert.getId());
                   response.setApiId(alert.getApi().getId());
                   response.setApiName(alert.getApi().getApiName());
                   response.setMessage(alert.getMessage());
                   response.setStatus(alert.getStatus().name());
                   response.setUrl(alert.getApi().getUrl());
                   response.setCreatedAt(LocalDateTime.now());
                   return response;
               })
               .toList();
               return openAlertsDTO;
    }

//    @CacheEvict(value={"userDashboard","adminDashboard"},allEntries = true)
    public MonitoringApi updateApi(Long apiId, ApiUpdateDTO apiUpdateDTO) {

        System.out.println("UPDATE API DB HIT");
        MonitoringApi api=validateOwnership(apiId);  //check krna ki ya apiId usi user ki h jo current ma login h

        if(apiUpdateDTO.getUrl()!=null)
            api.setUrl(apiUpdateDTO.getUrl());

        if(apiUpdateDTO.getApiName()!=null)
            api.setApiName(apiUpdateDTO.getApiName());

        if(apiUpdateDTO.getMonitoringInterval()!=null)
            api.setMonitorInterval(apiUpdateDTO.getMonitoringInterval());

        if(apiUpdateDTO.getMethod()!=null)
            api.setMethod(apiUpdateDTO.getMethod());

        return monitoringApiRepository.save(api);
    }

    @Transactional
//    @Cacheable("deleteApis")
    public void deleteApi(Long apiId) {
        MonitoringApi api=validateOwnership(apiId);
        monitoringApiRepository.delete(api);
    }

//    @Cacheable("allUsers")
    public List<getAllUserDTO> getAllUsers() {
        List<User> totalUsers=userRepository.findAll();

        List<getAllUserDTO> response=totalUsers.stream()
                .map(totaluser->{
                    getAllUserDTO getAll=new getAllUserDTO();

                    getAll.setId(totaluser.getId());
                    getAll.setName(totaluser.getName());
                    getAll.setRole(totaluser.getRole().toString());
                    getAll.setEmail(totaluser.getEmail());
                    getAll.setCreatedAt(totaluser.getCreatedAt());
                    getAll.setUserStatus(totaluser.getUserStatus());
                    return getAll;
                })
                .toList();
        return response;
    }

//    @Cacheable(value = "userDetails",key = "#userId")
    public UserDetailsDTO getUserDetailByUserId(Long userId) {

        System.out.println("GET USER DETAILS DB HIT");
        User user=userRepository.findById(userId)
                .orElseThrow(()->new UserNotFoundException("User Not Found"));

        Long totalApis=monitoringApiRepository.countByUserId(userId);
        Long statusTrue=monitoringApiRepository.countByUserIdAndIsActive(userId,true);
        Long statusFalse=monitoringApiRepository.countByUserIdAndIsActive(userId,false);
        Long totalAlerts=alertRepository.countByApiUserId(userId);
        Long totalStatusOpen=alertRepository.countByApiUserIdAndStatus(userId,AlertStatus.OPEN);
        Long totalStatusResolve=alertRepository.countByApiUserIdAndStatus(userId,AlertStatus.RESOLVED);
        Long upApis= monitoringApiRepository.countByUserIdAndCurrentStatus(
                                userId,
                                ApiStatus.UP);

        Long downApis= monitoringApiRepository.countByUserIdAndCurrentStatus(
                                userId,
                                ApiStatus.DOWN);

        UserDetailsDTO adminUserDeatilsDTO=new UserDetailsDTO();

        adminUserDeatilsDTO.setId(user.getId());
        adminUserDeatilsDTO.setName(user.getName());
        adminUserDeatilsDTO.setEmail(user.getEmail());
        adminUserDeatilsDTO.setRole(user.getRole().toString());
        adminUserDeatilsDTO.setCreatedAt(user.getCreatedAt());
        adminUserDeatilsDTO.setTotalApis(totalApis);
        adminUserDeatilsDTO.setActiveApis(statusTrue);
        adminUserDeatilsDTO.setInActiveApis(statusFalse);
        adminUserDeatilsDTO.setOpenAlerts(totalStatusOpen);
        adminUserDeatilsDTO.setResolvedAlerts(totalStatusResolve);
        adminUserDeatilsDTO.setTotalAlerts(totalAlerts);
        adminUserDeatilsDTO.setUpApis(upApis);
        adminUserDeatilsDTO.setDownApis(downApis);

        return adminUserDeatilsDTO;
    }

//    @Cacheable("adminDashboard")
    public AdminDashboardDTO adminDashboard() {

        System.out.println("ADMIN DASHBOARD DB HIT");
        Long totalUser=userRepository.count();
        Long totalApis=monitoringApiRepository.count();
        Long activeApis=monitoringApiRepository.countByIsActive(true);
        Long inActiveApis=monitoringApiRepository.countByIsActive(false);
        Long openAlerts=alertRepository.countByStatus(AlertStatus.OPEN);
        Long resolveAlert=alertRepository.countByStatus(AlertStatus.RESOLVED);
        Long totalAlerts=alertRepository.count();
        Long adminCount=userRepository.countByRole(Role.ADMIN);
        Long userCount=userRepository.countByRole(Role.USER);
        Long upApis= monitoringApiRepository.countByCurrentStatus(ApiStatus.UP);
        Long downApis= monitoringApiRepository.countByCurrentStatus(ApiStatus.DOWN);

        AdminDashboardDTO adminDashboardDTO=new AdminDashboardDTO();

        adminDashboardDTO.setTotalUsers(totalUser);
        adminDashboardDTO.setAdminCount(adminCount);
        adminDashboardDTO.setUserCount(userCount);
        adminDashboardDTO.setActiveApis(activeApis);
        adminDashboardDTO.setInactiveApis(inActiveApis);
        adminDashboardDTO.setTotalAlerts(totalAlerts);
        adminDashboardDTO.setTotalApis(totalApis);
        adminDashboardDTO.setOpenAlerts(openAlerts);
        adminDashboardDTO.setResolvedAlerts(resolveAlert);

        adminDashboardDTO.setUpApis(upApis);
        adminDashboardDTO.setDownApis(downApis);
        return adminDashboardDTO;
    }

//    @CacheEvict(value={"allUsers","userDetails","adminDashboard"},allEntries = true)
    public void userStatus(Long userId, UserStatus status) {

        System.out.println("USER STATUS DB HIT");
        User user=userRepository.findById(userId)
                .orElseThrow(()->new UserNotFoundException("User With Id :"+userId+"Not Found"));

        user.setUserStatus(status);
        userRepository.save(user);
    }

    //helper method for monitoring & trail check
    public ApiCheckResult executeApiCheck(String url, HttpMethodType method)
    {

        ApiCheckResult result=new ApiCheckResult();

        Long startTime=System.currentTimeMillis();
        try
        {
            ResponseEntity<String> response=webClient
                    .method(HttpMethod.valueOf(method.name()))
                    .uri(url)
                    .retrieve()
                    .toEntity(String.class)
                    .block();

            int statusCode=(response!=null)? response.getStatusCode().value() :500;

            Long responseTime=System.currentTimeMillis()-startTime;

            result.setStatusCode(statusCode);
            result.setResponseTime(responseTime);

            result.setStatus((statusCode>=200 && statusCode<400)?ApiStatus.UP:ApiStatus.DOWN);

            StatusSuggestionDTO dto=setSuggestion(statusCode);
            result.setReason(dto.getReason());
            result.setSuggestion(dto.getSuggestion());
        }
        catch (WebClientResponseException ex)
        {
            // Jab External API 4xx ya 5xx return kare (404, 401, 500, 502)
            int statusCode1=ex.getStatusCode().value();

            result.setStatusCode(statusCode1);
            result.setResponseTime(System.currentTimeMillis()-startTime);
            result.setStatus(ApiStatus.DOWN);

            StatusSuggestionDTO dto1=setSuggestion(statusCode1);
            result.setReason(dto1.getReason());
            result.setSuggestion(dto1.getSuggestion());
        }
        catch (WebClientRequestException ex)
        {
            // External API hit hi nahi ho payi (Server Down, DNS Fail, Connection Refused)
            result.setStatusCode(503);
            result.setResponseTime(System.currentTimeMillis() - startTime);
            result.setStatus(ApiStatus.DOWN);

            StatusSuggestionDTO dto = setSuggestion(503);
            result.setReason(dto.getReason());
            result.setSuggestion(dto.getSuggestion());
        }
        catch (Exception ex)
        {
            //hmara khud ka spring boot code/EMAIL/DB ma koi error aye to ya

            result.setStatusCode(500);
            result.setResponseTime(System.currentTimeMillis()-startTime);
            result.setStatus(ApiStatus.DOWN);

            StatusSuggestionDTO dto2=setSuggestion(500);
            result.setReason(dto2.getReason());
            result.setSuggestion(dto2.getSuggestion());
            throw new RuntimeException("Internal error while monitoring API:" + ex.getMessage());
        }
        return result;
    }

    // helper method for suggestion
    public StatusSuggestionDTO setSuggestion(Integer statusCode)
    {
        return suggestionService.getInsight(statusCode);
    }
}