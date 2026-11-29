package com.adpulse.adserving.config;

import com.adpulse.common.security.InternalApiKeyFilter;
import com.adpulse.common.security.SecurityProperties;
import com.adpulse.common.web.CorrelationConstants;
import feign.RequestInterceptor;
import org.slf4j.MDC;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class FeignConfig {

    @Bean
    public RequestInterceptor internalCallInterceptor(SecurityProperties securityProperties) {
        return template -> {
            template.header(InternalApiKeyFilter.HEADER, securityProperties.internalApiKey());
            String correlationId = MDC.get(CorrelationConstants.MDC_KEY);
            if (correlationId != null) {
                template.header(CorrelationConstants.HEADER, correlationId);
            }
        };
    }
}
