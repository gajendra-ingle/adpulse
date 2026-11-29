package com.adpulse.common.security;

import com.adpulse.common.dto.ApiError;
import com.adpulse.common.exception.ErrorCode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class RestAuthenticationEntryPoint implements AuthenticationEntryPoint {

    private final ObjectMapper objectMapper;

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response, AuthenticationException ex) throws IOException {
        boolean badCredentials = ex instanceof BadCredentialsException;
        ErrorCode code = badCredentials ? ErrorCode.INVALID_TOKEN : ErrorCode.UNAUTHORIZED;
        String message = badCredentials ? ex.getMessage() : "Authentication is required to access this resource";

        log.warn("Unauthorized request {} {}: {}", request.getMethod(), request.getRequestURI(), message);
        ErrorResponseWriter.write(response, objectMapper, ApiError.of(code, message, request.getRequestURI(), List.of()));
    }
}
