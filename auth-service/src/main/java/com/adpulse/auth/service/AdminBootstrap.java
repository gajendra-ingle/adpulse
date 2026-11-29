package com.adpulse.auth.service;

import com.adpulse.auth.config.AuthProperties;
import com.adpulse.auth.domain.Role;
import com.adpulse.auth.domain.User;
import com.adpulse.auth.domain.UserStatus;
import com.adpulse.auth.mapper.UserMapper;
import com.adpulse.common.util.LogMasker;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;


@Slf4j
@Component
@RequiredArgsConstructor
public class AdminBootstrap implements ApplicationRunner {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final AuthProperties authProperties;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (!StringUtils.hasText(authProperties.adminEmail()) || !StringUtils.hasText(authProperties.adminPassword())) {
            log.info("ADMIN_EMAIL/ADMIN_PASSWORD not set; skipping admin bootstrap");
            return;
        }
        String email = AuthService.normalizeEmail(authProperties.adminEmail());
        if (userMapper.existsByEmail(email)) {
            log.debug("Bootstrap admin already exists: {}", LogMasker.maskEmail(email));
            return;
        }
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        User admin = new User();
        admin.setEmail(email);
        admin.setPasswordHash(passwordEncoder.encode(authProperties.adminPassword()));
        admin.setFullName("Platform Administrator");
        admin.setRole(Role.ADMIN);
        admin.setStatus(UserStatus.ACTIVE);
        admin.setCreatedAt(now);
        admin.setUpdatedAt(now);
        userMapper.insert(admin);
        log.info("Bootstrap admin created: userId={}, email={}", admin.getId(), LogMasker.maskEmail(email));
    }
}
