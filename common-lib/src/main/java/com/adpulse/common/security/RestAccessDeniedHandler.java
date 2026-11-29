package com.adpulse.common.security;

import com.adpulse.common.dto.ApiError;
import com.adpulse.common.exception.ErrorCode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.List;


@Slf4j
@Component
@RequiredArgsConstructor
public class RestAccessDeniedHandler implements AccessDeniedHandler {

    private final ObjectMapper objectMapper;

    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response, AccessDeniedException ex)
            throws IOException {
        log.warn("Forbidden request {} {}", request.getMethod(), request.getRequestURI());
        ErrorResponseWriter.write(response, objectMapper, ApiError.of(
                ErrorCode.FORBIDDEN, "You do not have permission to perform this action", request.getRequestURI(), List.of()));
    }
}
