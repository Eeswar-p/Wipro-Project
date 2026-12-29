package com.sms.attendance.config;

import com.sms.common.exception.BusinessRuleException;
import com.sms.common.exception.ConflictException;
import com.sms.common.exception.ResourceNotFoundException;
import feign.RequestInterceptor;
import feign.codec.ErrorDecoder;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.MDC;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Configuration
public class FeignClientConfig {

    @Bean
    public RequestInterceptor authAndCorrelationInterceptor() {
        return template -> {
            String authHeader = resolveAuthorizationHeader();
            if (authHeader != null && !authHeader.isBlank()) {
                template.header(HttpHeaders.AUTHORIZATION, authHeader);
            }
            String traceId = MDC.get("traceId");
            if (traceId != null && !traceId.isBlank()) {
                template.header("X-Correlation-Id", traceId);
            }
        };
    }

    @Bean
    public ErrorDecoder feignErrorDecoder() {
        return (methodKey, response) -> switch (response.status()) {
            case 404 -> new ResourceNotFoundException("Downstream resource not found (" + methodKey + ")");
            case 409 -> new ConflictException("Downstream conflict (" + methodKey + ")");
            case 400 -> new BusinessRuleException("Invalid downstream request (" + methodKey + ")", HttpStatus.BAD_REQUEST);
            default -> {
                if (response.status() >= 500) {
                    yield new BusinessRuleException("Downstream service unavailable", HttpStatus.SERVICE_UNAVAILABLE, "SERVICE_UNAVAILABLE");
                }
                yield new BusinessRuleException("Downstream error: HTTP " + response.status(), HttpStatus.BAD_GATEWAY, "DOWNSTREAM_ERROR");
            }
        };
    }

    private String resolveAuthorizationHeader() {
        if (RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attrs) {
            HttpServletRequest request = attrs.getRequest();
            String header = request.getHeader(HttpHeaders.AUTHORIZATION);
            if (header != null && !header.isBlank()) {
                return header;
            }
        }
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth instanceof JwtAuthenticationToken jwtAuth) {
            return "Bearer " + jwtAuth.getToken().getTokenValue();
        }
        return null;
    }
}

