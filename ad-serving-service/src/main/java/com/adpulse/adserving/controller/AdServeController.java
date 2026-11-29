package com.adpulse.adserving.controller;

import com.adpulse.adserving.dto.AdRequest;
import com.adpulse.adserving.dto.AdResponse;
import com.adpulse.adserving.service.AdSelectionService;
import com.adpulse.common.event.DeviceType;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Ad serving (public)")
@RestController
@RequestMapping("/api/v1/ads")
@RequiredArgsConstructor
public class AdServeController {

    private final AdSelectionService adSelectionService;

    @Operation(summary = "Get the best ad for a placement. 204 means no eligible ad (no-fill).")
    @GetMapping("/serve")
    public ResponseEntity<AdResponse> serve(
            @RequestParam @NotBlank @Size(max = 100) String placementId,
            @RequestParam(required = false) @Pattern(regexp = "^[A-Za-z]{2}$", message = "must be an ISO-3166 alpha-2 country code") String country,
            @RequestParam(required = false) DeviceType device,
            @RequestParam(required = false) @Size(max = 50) String category,
            @RequestParam(required = false) @Pattern(regexp = "^\\d{2,4}x\\d{2,4}$", message = "must look like 300x250") String size) {

        return adSelectionService.selectAd(AdRequest.of(placementId, country, device, category, size))
                .map(ad -> ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(ad))
                .orElseGet(() -> ResponseEntity.noContent().build());
    }
}
