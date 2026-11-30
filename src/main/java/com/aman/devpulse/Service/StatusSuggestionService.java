package com.aman.devpulse.Service;

import com.aman.devpulse.DTO.StatusSuggestionDTO;
import org.springframework.stereotype.Service;

@Service
public class StatusSuggestionService {


    public StatusSuggestionDTO getInsight(Integer statusCode)
    {
        StatusSuggestionDTO response=new StatusSuggestionDTO();
        switch (statusCode)
        {
            case 200:
                response.setReason("Request processed successfully.");
                response.setSuggestion("API is healthy and responding normally" +
                        ".No action required");
                break;

            case 400:
                response.setReason("One or more request fields contain invalid or missing values.");
                response.setSuggestion("Check request parameters," +
                        "required fields and provide valid values as per the validation rules.");
                break;

            case 401:
                response.setReason("Authentication failed.");
                response.setSuggestion("Verify API token, JWT token,"+
                        "username/password or API key." +
                        "Ensure credentials are valid.");
                break;

            case 403:
                response.setReason("Access is denied.");
                response.setSuggestion("Verify user permissions,"+
                        "roles and access policies." +
                        "Check whether the account" +
                        "has permission to access this endpoint.");
                break;

            case 404:
                response.setReason("Requested endpoint does not exist.");
                response.setSuggestion("Verify endpoint URL." +
                        "Check spelling mistakes." +
                        "Confirm endpoint is deployed and available.");
                break;

            case 409:
                response.setReason("An account with the provided email address is already registered.");
                response.setSuggestion("Use a different email address or try logging in with your existing account.");
                break;

            case 429:
                response.setReason("Too Many Requests hit.Rate limit exceeded.");
                response.setSuggestion("Reduce request frequency."+
                        "Review API rate limit policy." +
                        "Implement retry with delay.");
                break;

            case 500:
                response.setReason("Unexpected error occurred on server.");
                response.setSuggestion("Please refresh the page and try again. If the issue persists, contact support.");
                break;

            case 502:
                response.setReason("We couldn't reach the server because the service address seems incorrect or unreachable.");
                response.setSuggestion("Please check the URL or try again in a few minutes. If the problem continues, contact support.");
                break;

            case 503:
                response.setReason("Service is currently unavailable.");
                response.setSuggestion("Please wait a moment and try again later.");
                break;

            case 504:
                response.setReason("Server took too long to respond Timeout.");
                response.setSuggestion("Please check your internet connection and refresh the page, or try again later.");
                break;

            case 301:
                response.setReason("Resource has been permanently moved to a new location.");
                response.setSuggestion("Update the monitored URL to the redirected destination." +
                        "Prefer HTTPS endpoint if available." +
                        "Verify endpoint configuration and redirects.");
                break;

            default:
                response.setReason("Unknown HTTP Status.");
                response.setSuggestion("Review server logs and monitoring data." +
                        "Investigate endpoint manually.");
        }
        return  response;
    }
}
