package com.aman.devpulse.GlobalExceptionHandler;

import com.aman.devpulse.CustomException.*;
import com.aman.devpulse.DTO.GlobalExceptionHandlerResponseDTO;
import com.aman.devpulse.DTO.StatusSuggestionDTO;
import com.aman.devpulse.GoodJSONFormat.ApiResponse;
import com.aman.devpulse.service.StatusSuggestionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.InternalAuthenticationServiceException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;

import org.springframework.security.core.AuthenticationException;
import org.springframework.web.reactive.function.client.WebClientRequestException;
import org.springframework.web.reactive.function.client.WebClientResponseException;

@RestControllerAdvice
public class GlobalExceptionHandler {

@Autowired
private StatusSuggestionService suggestionService;


    //yaha par spring security ka exception handle kr raha h hmara manually exception handler nhi
    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<GlobalExceptionHandlerResponseDTO>
    handleAuthenticationException(AuthenticationException ex) {

        HttpStatus status = HttpStatus.UNAUTHORIZED;

        GlobalExceptionHandlerResponseDTO response = errorSuggestion(
                status,
                "Authentication Failed",
                "Please provide valid authentication credentials."
        );

        return ResponseEntity.status(status).body(response);
    }


    //ya bhi spring ka h
    @ExceptionHandler(org.springframework.security.access.AccessDeniedException.class)
    public ResponseEntity<GlobalExceptionHandlerResponseDTO>
    handleSpringAccessDenied(
            org.springframework.security.access.AccessDeniedException ex) {

        HttpStatus status = HttpStatus.FORBIDDEN;

        GlobalExceptionHandlerResponseDTO response = errorSuggestion(
                status,
                "You are not allowed to access this API",
                "Your account does not have the required permission."
        );

        return ResponseEntity.status(status).body(response);
    }


    //agar koi field empty chod diya
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<GlobalExceptionHandlerResponseDTO> handleValidationException(MethodArgumentNotValidException ex)
    {
        HttpStatus status= HttpStatus.BAD_REQUEST;
        GlobalExceptionHandlerResponseDTO response=errorSuggestion(
                status,
                "Please Provide Valid Input",
                ex.getMessage()
        );
        return ResponseEntity
                .status(status)
                .body(response);
    }

    //user ki email already exist h
    @ExceptionHandler(UserAlredyExistsException.class)
    public ResponseEntity<GlobalExceptionHandlerResponseDTO> handleUserExists(UserAlredyExistsException ex)
    {
        HttpStatus status=HttpStatus.CONFLICT;
        GlobalExceptionHandlerResponseDTO response=errorSuggestion(
                status,
                "This Email Id Already Exists",
                ex.getMessage()
        );

        return ResponseEntity
                .status(status)
                .body(response);
    }

    //API id NOT found
    @ExceptionHandler(ApiIdNotFoundException.class)
    public ResponseEntity<GlobalExceptionHandlerResponseDTO> handleApiNotFound(ApiIdNotFoundException ex)
    {

        HttpStatus status=HttpStatus.NOT_FOUND;
        GlobalExceptionHandlerResponseDTO response=errorSuggestion(
                status,
                "Api Id NOT Found!",
                ex.getMessage()
        );

        return ResponseEntity
                .status(status)
                .body(response);
    }

    //User Not found
    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<GlobalExceptionHandlerResponseDTO> handleUserNotFound(UserNotFoundException ex)
    {
        HttpStatus status=HttpStatus.NOT_FOUND;
        GlobalExceptionHandlerResponseDTO response=errorSuggestion(
                status,
                "User Not Found",
                ex.getMessage()
        );
        return ResponseEntity
                .status(status)
                .body(response);
    }

    //Access denied exception
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<GlobalExceptionHandlerResponseDTO> handleAccessDenied(AccessDeniedException ex)
    {
        HttpStatus status=HttpStatus.FORBIDDEN;
        GlobalExceptionHandlerResponseDTO response=errorSuggestion(
                status,
                "You are NOT allowed to access this API",
                ex.getMessage()
        );

        return ResponseEntity
                .status(status)
                .body(response);
    }


    //agar galat data provide kiya to
    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<GlobalExceptionHandlerResponseDTO> handleIllegalState(IllegalStateException ex)
    {
        HttpStatus status=HttpStatus.INTERNAL_SERVER_ERROR;
        GlobalExceptionHandlerResponseDTO response=errorSuggestion(
                status,
                "Current User Id is missing",
                ex.getMessage()
        );

        return ResponseEntity
                .status(status)
                .body(response);
    }

    //error helper method
    public GlobalExceptionHandlerResponseDTO errorSuggestion(HttpStatus status,String message,String detail)
    {
        StatusSuggestionDTO suggestionDTO=suggestionService.getInsight(status.value());
        return new GlobalExceptionHandlerResponseDTO(
                false,
                message,
                detail,
                suggestionDTO.getReason(),
                suggestionDTO.getSuggestion(),
                LocalDateTime.now()
        );
    }


    // ya vo exception handle kraga jo mera methods handle nhi kr pa raha h
    @ExceptionHandler(Exception.class)
    public ResponseEntity<GlobalExceptionHandlerResponseDTO> handleGlobalException(Exception ex) {

        HttpStatus status = HttpStatus.INTERNAL_SERVER_ERROR;

        GlobalExceptionHandlerResponseDTO response = errorSuggestion(
                status,
                "Internal Server Error",
                "Something went wrong on the server."
        );

        return ResponseEntity
                .status(status)
                .body(response);
    }

    //spring ka disable exception method h
    @ExceptionHandler(DisabledException.class)
    public ResponseEntity<GlobalExceptionHandlerResponseDTO> handleDisabledUser(
            DisabledException ex) {

        HttpStatus status = HttpStatus.FORBIDDEN;

        GlobalExceptionHandlerResponseDTO response = errorSuggestion(
                status,
                "Your Account Is Inactive",
                "Your account has been deactivated. Please contact the admin to reactivate your account or create a new account."
        );

        return ResponseEntity.status(status).body(response);
    }

    //Monitoring Logs Error handle
    @ExceptionHandler(ConnectException.class)
    public ResponseEntity<GlobalExceptionHandlerResponseDTO> handleConnect(ConnectException ex)
    {
        HttpStatus status=HttpStatus.SERVICE_UNAVAILABLE;
        GlobalExceptionHandlerResponseDTO response=errorSuggestion(
                status,
                "Connection Refused",
                "Service Unavailable"
        );

        return ResponseEntity.status(status).body(response);
    }

    @ExceptionHandler(UnknownHostException.class)
    public ResponseEntity<GlobalExceptionHandlerResponseDTO> resolveUnknownHost(UnknownHostException ex)
    {
        HttpStatus status=HttpStatus.BAD_GATEWAY;

        GlobalExceptionHandlerResponseDTO response=errorSuggestion(
                status,
                "Please Check URL",
                "Bad Gateway"
        );

        return ResponseEntity.status(status).body(response);
    }

    @ExceptionHandler(SocketTimeoutException.class)
    public ResponseEntity<GlobalExceptionHandlerResponseDTO> handleSocketError(SocketTimeoutException ex)
    {
        HttpStatus status=HttpStatus.GATEWAY_TIMEOUT;

        GlobalExceptionHandlerResponseDTO response=errorSuggestion(
                status,
                "TimeOut",
                "Please check your internet connection and refresh the page, or try again later"
        );

        return ResponseEntity.status(status).body(response);
    }

    //wrong email or password ko handler
    @ExceptionHandler({BadCredentialsException.class, UsernameNotFoundException.class, InternalAuthenticationServiceException.class})
    public ResponseEntity<?> handleLoginException(Exception ex)
    {
        ApiResponse<?> response=new ApiResponse<>(
                false,
                "Invalid Email or Password",
                null,
                LocalDateTime.now()
        );

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
    }

    // NEW HANDLER: External WebClient API Errors (400 se 599 tak sab)
    @ExceptionHandler(WebClientResponseException.class)
    public ResponseEntity<GlobalExceptionHandlerResponseDTO> handleWebClientResponse(WebClientResponseException ex)
    {
        HttpStatus status=HttpStatus.resolve(ex.getStatusCode().value());

        if(status==null)
            status=HttpStatus.INTERNAL_SERVER_ERROR;

        // External API ka actual response body nikalein, agar khali ho toh ex.getMessage() lein
        String detailMessage=ex.getResponseBodyAsString();
        if(detailMessage==null||detailMessage.isBlank())
            detailMessage=ex.getMessage();

        GlobalExceptionHandlerResponseDTO response=errorSuggestion(
                status,
                "External API failed: "+ status.getReasonPhrase(),  // e.g., "Not Found", "Bad Gateway"
                detailMessage
        );

        return ResponseEntity.status(status).body(response);
    }

    @ExceptionHandler(WebClientRequestException.class)
    public ResponseEntity<GlobalExceptionHandlerResponseDTO> handleWebClientResponse(WebClientRequestException ex)
    {
        HttpStatus status=HttpStatus.SERVICE_UNAVAILABLE;

        String detailMessage=ex.getMessage();

        if(detailMessage==null||detailMessage.isBlank())
            detailMessage=ex.getMessage();

        GlobalExceptionHandlerResponseDTO responseDTO=errorSuggestion(
                status,
                "Target Server is Unreachable: "+status.getReasonPhrase(),
                detailMessage
        );

        return ResponseEntity.status(status).body(responseDTO);
    }

    //Access Token expired
    @ExceptionHandler(AccessTokenExpiredException.class)
    public ResponseEntity<GlobalExceptionHandlerResponseDTO> handleAccessToken(AccessTokenExpiredException ex)
    {
        GlobalExceptionHandlerResponseDTO response=new GlobalExceptionHandlerResponseDTO(
                false,
                "ACCESS_TOKEN_EXPIRED",
                "Your access token has expired.",
                "The authentication token provided in the request header is no longer valid.",
                "Please call the /refresh-token endpoint to get a new access token.",
                LocalDateTime.now()
        );

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
    }

    //JWT Refresh token expired
    @ExceptionHandler(RefreshTokenExpiredException.class)
    public ResponseEntity<GlobalExceptionHandlerResponseDTO> handleRefreshToken(RefreshTokenExpiredException ex)
    {
        GlobalExceptionHandlerResponseDTO responseDTO=new GlobalExceptionHandlerResponseDTO(
                false,
                "REFRESH_TOKEN_EXPIRED",
                "Your session has expired.",
                "Your refresh token is expired or invalid.",
                "Please log in again with your email and password.",
                LocalDateTime.now()
        );
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(responseDTO);
    }

    //Incorrect Password ya loggin user ka change password sa ana vali exception h
    @ExceptionHandler(IncorrectPasswordException.class)
    public ResponseEntity<GlobalExceptionHandlerResponseDTO> handleIncorrectPassword(IncorrectPasswordException ex)
    {
        GlobalExceptionHandlerResponseDTO response=new GlobalExceptionHandlerResponseDTO(
                false,
                ex.getMessage(),
                "Incorrect current password.",
                "The current password you entered does not match your existing account password.",
                "Please check your current password (ensure Caps Lock is off) and try again, or log out and use 'Forgot Password' to reset it.",
                LocalDateTime.now()
        );

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    //invalid OTP
    @ExceptionHandler(InvalidOTPException.class)
    public ResponseEntity<GlobalExceptionHandlerResponseDTO> handleInvalidOtp(InvalidOTPException ex)
    {
        GlobalExceptionHandlerResponseDTO response=new GlobalExceptionHandlerResponseDTO(
                false,
                ex.getMessage(),
                "Incorrect OTP entered.",
                "The verification code you provided does not match the OTP sent to your registered email.",
                "Please check your latest email for the exact code and enter it again, or request a new OTP.",
                LocalDateTime.now()
        );

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    //handle Trial limit Exceeded
    @ExceptionHandler(TrialLimitExceededException.class)
    public ResponseEntity<GlobalExceptionHandlerResponseDTO> handleTrialExceeded(TrialLimitExceededException ex)
    {
        GlobalExceptionHandlerResponseDTO response=new GlobalExceptionHandlerResponseDTO(
                false,
                ex.getMessage(),
                "Free trial limit Exceeded.",
                "Your Free APIs Trial was Exceeded.",
                "To Continue APIs Monitoring Sign-in.",
                LocalDateTime.now()
        );
        return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).body(response);
    }
}