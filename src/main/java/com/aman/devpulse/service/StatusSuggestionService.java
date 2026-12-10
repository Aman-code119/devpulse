package com.aman.devpulse.service;

import com.aman.devpulse.DTO.StatusSuggestionDTO;
import org.springframework.stereotype.Service;

@Service
public class StatusSuggestionService {


    public StatusSuggestionDTO getInsight(Integer statusCode)
    {
        StatusSuggestionDTO response=new StatusSuggestionDTO();

        if(statusCode==null) {

            response.setReason("No Http status code received.");
            response.setSuggestion("Check if the target server is reachable and responding.");
        }

        switch (statusCode)
        {
            case 0:
                response.setReason("Network or DNS resolution failure.");
                response.setSuggestion("Verify the domain name,DNS records, and ensure the server is publicly accessible.");
                break;

            case 200:
                response.setReason("Request processed successfully.");
                response.setSuggestion("API is healthy and responding normally. No action required");
                break;

            case 201:
                response.setReason("Resource created successfully.");
                response.setSuggestion("POST request succeeded and a new resource was created. No action required.");
                break;

            case 202:
                response.setReason("Request accepted for processing.");
                response.setSuggestion("API accepted the request asynchronously. No action required.");
                break;

            case 204:
                response.setReason("Request succeeded with no response body.");
                response.setSuggestion("Expected behavior for DELETE or update operations. No action required.");
                break;

            case 301:
            case 302:
                response.setReason("Resource has been permanently moved to a new location.");
                response.setSuggestion("Update the monitored URL to the redirected destination. Prefer HTTPS endpoint if available.");
                break;

            case 400:
                response.setReason("One or more request fields contain invalid or missing values.");
                response.setSuggestion("Check request parameters,required fields and provide valid values as per the validation rules.");
                break;

            case 401:
                response.setReason("Authentication failed.");
                response.setSuggestion("Verify API token, JWT token,username/password or API key.Ensure credentials are valid.");
                break;

            case 403:
                response.setReason("Access is denied.");
                response.setSuggestion("Verify user permissions,roles and access policies.Check whether the account,has permission to access this endpoint.");
                break;

            case 404:
                response.setReason("Requested endpoint does not exist.");
                response.setSuggestion("Verify endpoint URL.Check spelling mistakes.Confirm endpoint is deployed and available.");
                break;

            case 405:
                response.setReason("HTTP method not allowed on this endpoint.");
                response.setSuggestion("Check whether this URL expects GET, POST, PUT, PATCH, or DELETE.");
                break;

            case 409:
                response.setReason("An account with the provided email address is already registered.");
                response.setSuggestion("Use a different email address or try logging in with your existing account.");
                break;

            case 415:
                response.setReason("Unsupported Media Type.");
                response.setSuggestion("Ensure the Content-Type header (e.g., application/json) matches what the API expects.");
                break;

            case 422:
                response.setReason("Unprocessable Entity — semantic validation failed.");
                response.setSuggestion("JSON syntax is valid, but field values failed server-side validation rules.");
                break;


            case 429:
                response.setReason("Too Many Requests hit.Rate limit exceeded.");
                response.setSuggestion("Increase the monitoring interval or review the target API's rate limit policy.");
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


            default:
                response.setReason("Unknown HTTP Status.");
                response.setSuggestion("Review server logs and monitoring data." +
                        "Investigate endpoint manually.");
        }
        return  response;
    }
}
