package com.aman.devpulse.service;

import com.aman.devpulse.DTO.StatusSuggestionDTO;
import com.aman.devpulse.Entity.MonitoringApi;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.client.WebClient;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.time.LocalDateTime;

@Service
public class EmailService {


    @Value("${brevo.api.key}")
    private String brevoApiKey;

    @Value("${brevo.sender.email}")
    private String senderEmail;

    private final WebClient brevoClient = WebClient.create("https://api.brevo.com");

    @Autowired
    private StatusSuggestionService suggestionService;


    public void sendMail(MonitoringApi api,Integer statusCode) {

        StatusSuggestionDTO suggestionDTO =
                suggestionService.getInsight(statusCode);

        String email = api.getUser().getEmail();
        String reason=null;
        String suggestion=null;
        String code=null;

        if(statusCode==null||statusCode==0)
        {
            reason="No Response Received.";
            suggestion="Check network connectivity or server availability.";
            code=(statusCode==null)?"N/A":statusCode.toString();
        }
        else if (suggestionDTO!=null) {

            reason=suggestionDTO.getReason();
            suggestion=suggestionDTO.getSuggestion();
            code=statusCode.toString();
        }
        else {
            reason="Unknown error.";
            suggestion="Check Application logs.";
        }

        String body =
                "Hello "
                        + api.getUser().getName()
                        + ",\n\n"

                        + "DevPulse detected an issue "
                        + "with your monitored API.\n\n"

                        + "API Name : "
                        + api.getApiName()
                        + "\n\n"

                        + "URL : "
                        + api.getUrl()
                        + "\n\n"

                        + "Status : DOWN\n\n"

                        + "Status Code : "
                        + code
                        + "\n\n"

                        + "Reason : "
                        + reason
                        + "\n\n"

                        + "Suggested Action :\n"
                        + suggestion
                        + "\n\n"

                        + "Time : "
                        + LocalDateTime.now()
                        + "\n\n"

                        + "Regards,\n"
                        + "DevPulse Monitoring System";

        sendCoreEmail(email,"🚨 DevPulse Alert - API Down", body);
    }

    public void sendResolveMail(MonitoringApi api)
    {
        String email = api.getUser().getEmail();

        String body =
                "Hello "
                        + api.getUser().getName()
                        + ",\n\n"

                        + "DevPulse detected that your monitored API has recovered successfully." +
                        "\n\n"

                        + "API Name : "
                        + api.getApiName()
                        + "\n\n"

                        + "URL : "
                        + api.getUrl()
                        + "\n\n"

                        + "Current Status : UP\n\n"

                        + "Message: "
                        + "The service is now responding normally"
                        + "\n\n"

                        + "Time : "
                        + LocalDateTime.now()
                        + "\n\n"

                        + "Regards,\n"
                        + "DevPulse Monitoring System";

        sendCoreEmail(email, "✅ DevPulse Alert - API Recovered", body);
    }

    public void sendOTPMail(String email,String otp)
    {
        sendCoreEmail(email, "DevPulse Password Reset OTP", "Your OTP is : " + otp);
    }

    public void sendSimpleMail(String email,String subject,String message)
    {
        sendCoreEmail(email, subject, message);
    }

    public void sendCoreEmail(String to, String subject, String body) {
        Map<String, Object> payload = Map.of(
                "sender", Map.of("name", "DevPulse Monitoring", "email", senderEmail),
                "to", List.of(Map.of("email", to)),
                "subject", subject,
                "textContent", body
        );

        brevoClient.post()
                .uri("/v3/smtp/email")
                .header("api-key", brevoApiKey)
                .header(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE)
                .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .bodyValue(payload)
                .retrieve()
                .bodyToMono(String.class)
                .block(Duration.ofSeconds(15));
    }
}