package com.aman.devpulse.service;

import com.aman.devpulse.DTO.StatusSuggestionDTO;
import com.aman.devpulse.Entity.MonitoringApi;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    @Autowired
    private StatusSuggestionService suggestionService;


    public void sendMail(MonitoringApi api,Integer statusCode) {

        SimpleMailMessage message=new SimpleMailMessage();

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
        message.setTo(email);
        message.setSubject("🚨 DevPulse Alert - API Down");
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

        message.setText(body);
        mailSender.send(message);
    }

    public void sendResolveMail(MonitoringApi api)
    {
        String email = api.getUser().getEmail();
        SimpleMailMessage message=new SimpleMailMessage();
        message.setTo(email);
        message.setSubject("Good news!");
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

        message.setText(body);
        mailSender.send(message);
    }

    public void sendOTPMail(String email,String otp)
    {
        SimpleMailMessage mail=new SimpleMailMessage();

        mail.setTo(email);
        mail.setSubject("Devpulse Password Reset OTP");
        mail.setText("Your OTP is : " + otp +
                "\nValid for 5 Minutes.");
        mailSender.send(mail);
    }
}