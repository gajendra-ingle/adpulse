package com.adpulse.adserving.controller;

import com.adpulse.adserving.service.TrackingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.Base64;

@Tag(name = "Tracking (public)")
@RestController
@RequestMapping("/api/v1/track")
@RequiredArgsConstructor
public class TrackingController {

    // 1x1 transparent GIF
    private static final byte[] PIXEL = Base64.getDecoder().decode("R0lGODlhAQABAIAAAAAAAP///yH5BAEAAAAALAAAAAABAAEAAAIBRAA7");

    private final TrackingService trackingService;

    @Operation(summary = "Impression pixel: returns a 1x1 GIF and records the impression")
    @GetMapping("/impression")
    public ResponseEntity<byte[]> impression(@RequestParam("t") @NotBlank @Size(max = 4096) String token) {
        trackingService.recordImpression(token);
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .contentType(MediaType.IMAGE_GIF)
                .body(PIXEL);
    }

    @Operation(summary = "Click redirect: records the click and sends the user to the landing page (302)")
    @GetMapping("/click")
    public ResponseEntity<Void> click(@RequestParam("t") @NotBlank @Size(max = 4096) String token) {
        String landingUrl = trackingService.recordClick(token);
        return ResponseEntity.status(HttpStatus.FOUND)
                .cacheControl(CacheControl.noStore())
                .location(URI.create(landingUrl))
                .build();
    }
}
