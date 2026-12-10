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
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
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
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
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
    private ObjectMapper objectMapper;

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


        //DB ka headerJson sting ko Map<String,string> me convert kiya h
        Map<String, String> headersMap = null;
        if (api.getHeaderJson() != null && !api.getHeaderJson().isBlank()) {
            try {
                headersMap = objectMapper.readValue(
                        api.getHeaderJson(),
                        new TypeReference<>(){});
            } catch (Exception e) {
                System.out.println("Invalid headers JSON for API ID " + api.getId() + ": " + e.getMessage());
            }
        }

        //call helper method for check apis
        ApiCheckResult result = executeApiCheck(api.getUrl(), api.getMethod(), headersMap, api.getRequestBody(), api.getExpectedStatusCode());

        int statusCode= result.getStatusCode();
        Long responseTime= result.getResponseTime();

        // 1. Pehle MonitoringLog save karo taaki status aur logs kabhi out-of-sync na hon
        MonitoringLog savedLog=saveLog(api,statusCode,responseTime,result.getStatus());

        // 2.for UP Case
        if(result.getStatus()==ApiStatus.UP)
        {
            api.setCurrentStatus(ApiStatus.UP);
            monitoringApiRepository.save(api);

            Alert exist=alertRepository.findByApiAndStatus(api,AlertStatus.OPEN);
            if(exist!=null)
            {
                exist.setStatus(AlertStatus.RESOLVED);
                alertRepository.save(exist);

                try {

                    //yaha par rabbitmq resolve mail bhej raha ha queue ma
                    rabbitMQProducerService.sendMessage(new EmailMessageDTO(api.getId(), statusCode, "UP"));
                }catch (Exception ex)
                {
                    System.err.println("RabbitMQ resolve alert failed for API : "+api.getApiName() + " : "+ex.getMessage());
                }
            }
            return savedLog;
        }

        // for DOWN Case
        handleDownAlert(api,statusCode);
        return savedLog;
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
            alert.setMessage(api.getApiName()+"  API is DOWN with statusCode :" +statusCode);
            alertRepository.save(alert);

            try {
                //yaha par rabbitmq email bhej raha h queue ma
                rabbitMQProducerService.sendMessage(
                        new EmailMessageDTO(
                                api.getId(),
                                statusCode,
                                "DOWN"
                        )
                );
            }catch (Exception ex)
            {
                System.err.println("RabbitMQ down alert failed for API : "+api.getApiName()+" :"+exist.getMessage());
            }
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

        LocalDateTime now=LocalDateTime.now();

        for (MonitoringApi api : apis) {

            try {
                int interval=(api.getMonitorInterval()!=null && api.getMonitorInterval()>0)
                        ?api.getMonitorInterval():60;

                LocalDateTime lastChecked=api.getCreatedAt();
                boolean isDue=(lastChecked==null)|| Duration.between(lastChecked,now).getSeconds()>=interval;

                if(!isDue)
                {
                    continue; //abhi is api ka time nhi hua ,skip kr
                }

                //phele lastcreatedat save kro taaki monitoringLog() fresh timestamp ka saath api fetch kre
                api.setCreatedAt(now);
                monitoringApiRepository.save(api);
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

        MonitoringApi api=validateOwnership(apiId);  //check krna ki ya apiId usi user ki h jo current ma login h

        if(apiUpdateDTO.getUrl()!=null)
            api.setUrl(apiUpdateDTO.getUrl());

        if(apiUpdateDTO.getApiName()!=null)
            api.setApiName(apiUpdateDTO.getApiName());

        if(apiUpdateDTO.getMonitoringInterval()!=null)
            api.setMonitorInterval(apiUpdateDTO.getMonitoringInterval());

        if(apiUpdateDTO.getMethod()!=null)
            api.setMethod(apiUpdateDTO.getMethod());

        if (apiUpdateDTO.getExpectedStatusCode() != null) {
            Integer expectedCode = (apiUpdateDTO.getExpectedStatusCode() > 0)
                    ? apiUpdateDTO.getExpectedStatusCode()
                    : null;
            api.setExpectedStatusCode(expectedCode);
        }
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

    //helper method for monitoring & trail
    public ApiCheckResult executeApiCheck(String url, HttpMethodType method) {
        return executeApiCheck(url, method, null, null, null);
    }

    // Naya Production-Ready Black-Box Check Engine
    public ApiCheckResult executeApiCheck(String url, HttpMethodType method, Map<String, String> headers, String requestBody, Integer expectedStatusCode) {
        ApiCheckResult result = new ApiCheckResult();
        long startTime = System.currentTimeMillis();

        try {
            HttpMethod httpMethod = HttpMethod.valueOf(method.name());

            WebClient.RequestBodySpec requestSpec = webClient
                    .method(httpMethod)
                    .uri(url);

            // 1. Custom Headers attach karo (Auth Token, API Key, etc.)
            if (headers != null && !headers.isEmpty()) {
                headers.forEach((key, value) -> {
                    if (key != null && !key.isBlank() && value != null) {
                        requestSpec.header(key, value);
                    }
                });
            }

            // 2. POST / PUT / PATCH ke liye Request Body attach karo
            boolean supportsBody = method == HttpMethodType.POST
                    || method == HttpMethodType.PUT
                    || method == HttpMethodType.PATCH;

            WebClient.RequestHeadersSpec<?> finalRequest;
            if (supportsBody && requestBody != null && !requestBody.isBlank()) {
                // Agar user ne Content-Type nahi diya toh default application/json set karo
                boolean hasContentType = headers != null && headers.keySet().stream()
                        .anyMatch(k -> k.equalsIgnoreCase(HttpHeaders.CONTENT_TYPE));
                if (!hasContentType) {
                    requestSpec.header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE);
                }
                finalRequest = requestSpec.bodyValue(requestBody);
            } else {
                finalRequest = requestSpec;
            }

            // 3. Request execute karo
            ResponseEntity<String> response = finalRequest
                    .retrieve()
                    .toEntity(String.class)
                    .block();

            int statusCode = (response != null) ? response.getStatusCode().value() : 500;
            long responseTime = System.currentTimeMillis() - startTime;

            result.setStatusCode(statusCode);
            result.setResponseTime(responseTime);


            //Response Body capture with 3000 char limit ---
            String rawBody = (response != null) ? response.getBody() : null;
            if (rawBody != null && rawBody.length() > 3000) {
                rawBody = rawBody.substring(0, 3000) + "\n... [Response truncated]";
            }
            result.setResponseBody(rawBody);

            // 4. Expected Status Code rule check karo (null hai toh 2xx ko UP maano)

            boolean hasExpectedCode=(expectedStatusCode!=null && expectedStatusCode>0);
            boolean isUp = hasExpectedCode? (statusCode == expectedStatusCode) : (statusCode >= 200 && statusCode < 300);

            result.setStatus(isUp ? ApiStatus.UP : ApiStatus.DOWN);

            if (!isUp && hasExpectedCode) {
                result.setReason("Expected HTTP " + expectedStatusCode + " but received HTTP " + statusCode);
                result.setSuggestion("Verify endpoint behavior or update the expected status code rule.");
            } else {
                StatusSuggestionDTO dto = setSuggestion(statusCode);
                result.setReason(dto.getReason());
                result.setSuggestion(dto.getSuggestion());
            }

        } catch (WebClientResponseException ex) {
            // External API ne 4xx ya 5xx return kiya (401, 403, 404, 500, 502)
            int statusCode = ex.getStatusCode().value();
            long responseTime = System.currentTimeMillis() - startTime;

            result.setStatusCode(statusCode);
            result.setResponseTime(responseTime);

            // --- NEW: Error Response Body capture with 3000 char limit ---
            String errBody = ex.getResponseBodyAsString();
            if (errBody != null && errBody.length() > 3000) {
                errBody = errBody.substring(0, 3000) + "\n... [Response truncated]";
            }

            // Edge case: Agar user ne jaan-boojh kar expectedStatusCode = 404 ya 401 set kiya ho
            boolean hasExpectedCode = (expectedStatusCode != null && expectedStatusCode > 0);
            boolean isUp = hasExpectedCode
                    ? (statusCode == expectedStatusCode)
                    : (statusCode >= 200 && statusCode < 300);

            result.setStatus(isUp ? ApiStatus.UP : ApiStatus.DOWN);
            StatusSuggestionDTO dto = setSuggestion(statusCode);
            result.setReason(dto.getReason());
            result.setResponseBody(errBody);
            result.setSuggestion(dto.getSuggestion());

        } catch (WebClientRequestException ex) {
            // Real Network / DNS / Timeout Failure (Koi HTTP status code nahi aaya)
            result.setStatusCode(0);
            result.setResponseTime(System.currentTimeMillis() - startTime);
            result.setStatus(ApiStatus.DOWN);

            String msg = ex.getMessage() != null ? ex.getMessage().toLowerCase() : "";
            Throwable rootCause = ex.getMostSpecificCause();
            String causeName = rootCause.getClass().getSimpleName().toLowerCase();

            if (causeName.contains("unknownhost") || msg.contains("failed to resolve")) {
                result.setReason("DNS Resolution Failed — Domain does not exist.");
                result.setSuggestion("Check the URL spelling or verify that the domain DNS records are active.");
            } else if (causeName.contains("timeout") || msg.contains("timed out")) {
                result.setReason("Connection Timed Out — Server took too long to respond (>10s).");
                result.setSuggestion("Check if the target server is overloaded, slow, or blocked by a firewall.");
            } else {
                result.setReason("Connection Refused — Unable to reach the target server.");
                result.setSuggestion("Ensure the server is running and accessible over the public internet.");
            }

        } catch (Exception ex) {
            // Internal unexpected error (Scheduler crash na ho isliye throw hata diya)
            result.setStatusCode(500);
            result.setResponseTime(System.currentTimeMillis() - startTime);
            result.setStatus(ApiStatus.DOWN);
            result.setReason("Internal monitoring error: " + ex.getMessage());
            result.setSuggestion("Check URL format, headers, or JSON request body syntax.");
        }

        return result;
    }

    // helper method for suggestion
    public StatusSuggestionDTO setSuggestion(Integer statusCode)
    {
        return suggestionService.getInsight(statusCode);
    }
}