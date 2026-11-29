package com.adpulse.adserving;

import com.adpulse.adserving.config.AdServingProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.security.servlet.UserDetailsServiceAutoConfiguration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication(scanBasePackages = "com.adpulse", exclude = UserDetailsServiceAutoConfiguration.class)
@EnableFeignClients
@EnableScheduling
@EnableConfigurationProperties(AdServingProperties.class)
public class AdServingApplication {

    public static void main(String[] args) {
        SpringApplication.run(AdServingApplication.class, args);
    }
}
