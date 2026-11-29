package com.adpulse.auth.service;

import com.adpulse.auth.config.AuthProperties;
import com.adpulse.auth.domain.RefreshToken;
import com.adpulse.auth.domain.Role;
import com.adpulse.auth.domain.User;
import com.adpulse.auth.domain.UserStatus;
import com.adpulse.auth.dto.AuthResponse;
import com.adpulse.auth.dto.LoginRequest;
import com.adpulse.auth.dto.RegisterRequest;
import com.adpulse.auth.dto.UserResponse;
import com.adpulse.auth.mapper.RefreshTokenMapper;
import com.adpulse.auth.mapper.UserMapper;
import com.adpulse.common.exception.AdPulseException;
import com.adpulse.common.exception.ConflictException;
import com.adpulse.common.exception.ErrorCode;
import com.adpulse.common.security.JwtService;
import com.adpulse.common.util.LogMasker;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Locale;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private static final String TOKEN_TYPE = "Bearer";

    private final UserMapper userMapper;
    private final RefreshTokenMapper refreshTokenMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthProperties authProperties;

    private String dummyPasswordHash;

    @PostConstruct
    void init() {
        dummyPasswordHash = passwordEncoder.encode("timing-attack-guard");
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String email = normalizeEmail(request.email());
        if (userMapper.existsByEmail(email)) {
            log.warn("Registration rejected, email already registered: {}", LogMasker.maskEmail(email));
            throw new ConflictException(ErrorCode.DUPLICATE_RESOURCE, "An account with this email already exists");
        }

        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        User user = new User();
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setFullName(request.fullName().trim());
        user.setRole(Role.ADVERTISER);           // admins are never self-registered
        user.setStatus(UserStatus.ACTIVE);
        user.setCreatedAt(now);
        user.setUpdatedAt(now);
        userMapper.insert(user);

        log.info("User registered: userId={}, role={}", user.getId(), user.getRole());
        return issueTokens(user);
    }

    @Transactional
    public AuthResponse login(LoginRequest request) {
        String email = normalizeEmail(request.email());
        User user = userMapper.findByEmail(email).orElse(null);

        boolean passwordMatches = passwordEncoder.matches(
                request.password(), user != null ? user.getPasswordHash() : dummyPasswordHash);
        if (user == null || !passwordMatches) {
            log.warn("Login failed, invalid credentials for {}", LogMasker.maskEmail(email));
            throw new AdPulseException(ErrorCode.INVALID_CREDENTIALS, "Invalid email or password");
        }
        ensureActive(user);

        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        userMapper.updateLastLogin(user.getId(), now);
        user.setLastLoginAt(now);

        log.info("User logged in: userId={}", user.getId());
        return issueTokens(user);
    }


    @Transactional(noRollbackFor = AdPulseException.class)
    public AuthResponse refresh(String rawRefreshToken) {
        RefreshToken stored = refreshTokenMapper.findByTokenHash(TokenHasher.sha256(rawRefreshToken))
                .orElseThrow(() -> {
                    log.warn("Refresh rejected: unknown refresh token");
                    return invalidRefreshToken();
                });

        if (stored.isRevoked()) {
            int revoked = refreshTokenMapper.revokeAllForUser(stored.getUserId());
            log.warn("SECURITY: refresh token reuse detected for userId={}; revoked {} active session(s)", stored.getUserId(), revoked);
            throw invalidRefreshToken();
        }
        if (stored.getExpiresAt().isBefore(OffsetDateTime.now(ZoneOffset.UTC))) {
            log.info("Refresh rejected: token expired for userId={}", stored.getUserId());
            throw new AdPulseException(ErrorCode.INVALID_TOKEN, "Refresh token has expired, please log in again");
        }

        User user = userMapper.findById(stored.getUserId()).orElseThrow(this::invalidRefreshToken);
        ensureActive(user);

        refreshTokenMapper.revoke(stored.getId());
        log.info("Refresh token rotated for userId={}", user.getId());
        return issueTokens(user);
    }

    @Transactional
    public void logout(String rawRefreshToken) {
        refreshTokenMapper.findByTokenHash(TokenHasher.sha256(rawRefreshToken)).ifPresentOrElse(
                token -> {
                    refreshTokenMapper.revoke(token.getId());
                    log.info("User logged out: userId={}", token.getUserId());
                },
                () -> log.debug("Logout called with unknown refresh token; nothing to revoke"));
    }

    // Nightly clean-up so the refresh_tokens table does not grow forever.
    @Scheduled(cron = "${adpulse.auth.cleanup-cron:0 30 2 * * *}")
    @Transactional
    public void purgeExpiredRefreshTokens() {
        int deleted = refreshTokenMapper.deleteExpiredBefore(OffsetDateTime.now(ZoneOffset.UTC));
        log.info("Expired refresh tokens purged: count={}", deleted);
    }

    private AuthResponse issueTokens(User user) {
        String accessToken = jwtService.generateAccessToken(user.getId(), user.getEmail(), user.getRole().name());

        String rawRefreshToken = TokenHasher.newOpaqueToken();
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setUserId(user.getId());
        refreshToken.setTokenHash(TokenHasher.sha256(rawRefreshToken));
        refreshToken.setExpiresAt(now.plus(authProperties.refreshTokenTtl()));
        refreshToken.setCreatedAt(now);
        refreshTokenMapper.insert(refreshToken);

        return new AuthResponse(accessToken, rawRefreshToken, TOKEN_TYPE, jwtService.accessTokenTtlSeconds(), UserResponse.from(user));
    }

    private void ensureActive(User user) {
        if (user.getStatus() != UserStatus.ACTIVE) {
            log.warn("Access blocked for userId={} with status={}", user.getId(), user.getStatus());
            throw new AdPulseException(ErrorCode.ACCOUNT_DISABLED,
                    "Account is " + user.getStatus().name().toLowerCase(Locale.ROOT));
        }
    }

    private AdPulseException invalidRefreshToken() {
        return new AdPulseException(ErrorCode.INVALID_TOKEN, "Refresh token is invalid");
    }

    static String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
