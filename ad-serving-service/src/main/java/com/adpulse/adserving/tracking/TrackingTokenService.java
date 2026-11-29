package com.adpulse.adserving.tracking;

import com.adpulse.adserving.config.AdServingProperties;
import com.adpulse.common.exception.AdPulseException;
import com.adpulse.common.exception.ErrorCode;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;


@Component
public class TrackingTokenService {

    private static final String HMAC_ALGORITHM = "HmacSHA256";
    private static final Base64.Encoder ENCODER = Base64.getUrlEncoder().withoutPadding();
    private static final Base64.Decoder DECODER = Base64.getUrlDecoder();

    private final byte[] secret;
    private final Duration ttl;
    private final ObjectMapper objectMapper;

    public TrackingTokenService(AdServingProperties properties, ObjectMapper objectMapper) {
        this.secret = properties.trackingTokenSecret().getBytes(StandardCharsets.UTF_8);
        if (secret.length < 32) {
            throw new IllegalStateException("TRACKING_TOKEN_SECRET must be at least 32 bytes long");
        }
        this.ttl = properties.trackingTokenTtl();
        this.objectMapper = objectMapper;
    }

    public String sign(TrackingPayload payload) {
        try {
            String body = ENCODER.encodeToString(objectMapper.writeValueAsBytes(payload));
            return body + "." + ENCODER.encodeToString(hmac(body));
        } catch (JsonProcessingException e) {
            throw new AdPulseException(ErrorCode.INTERNAL_ERROR, "Could not create tracking token", e);
        }
    }

    public TrackingPayload verify(String token) {
        int dot = token.indexOf('.');
        if (dot <= 0 || dot == token.length() - 1) {
            throw invalid();
        }
        String body = token.substring(0, dot);
        byte[] signature;
        try {
            signature = DECODER.decode(token.substring(dot + 1));
        } catch (IllegalArgumentException e) {
            throw invalid();
        }
        if (!MessageDigest.isEqual(hmac(body), signature)) {
            throw invalid();
        }

        TrackingPayload payload;
        try {
            payload = objectMapper.readValue(DECODER.decode(body), TrackingPayload.class);
        } catch (IOException | IllegalArgumentException e) {
            throw invalid();
        }
        if (Instant.ofEpochSecond(payload.issuedAtEpochSecond()).plus(ttl).isBefore(Instant.now())) {
            throw new AdPulseException(ErrorCode.INVALID_TRACKING_TOKEN, "Tracking link has expired");
        }
        return payload;
    }

    private byte[] hmac(String data) {
        try {
            Mac mac = Mac.getInstance(HMAC_ALGORITHM);   // Mac is not thread-safe, so create one per call
            mac.init(new SecretKeySpec(secret, HMAC_ALGORITHM));
            return mac.doFinal(data.getBytes(StandardCharsets.US_ASCII));
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("HmacSHA256 is not available", e);
        }
    }

    private static AdPulseException invalid() {
        return new AdPulseException(ErrorCode.INVALID_TRACKING_TOKEN, "Tracking link is invalid");
    }
}
