package com.smartgaon.ai.smartgaon_api.gaonsaathi.controller;

import com.smartgaon.ai.smartgaon_api.gaonsaathi.dto.GaonSaathiChatRequest;
import com.smartgaon.ai.smartgaon_api.gaonsaathi.dto.GaonSaathiChatResponse;
import com.smartgaon.ai.smartgaon_api.gaonsaathi.service.GaonSaathiRagService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

@RestController
@RequestMapping("/api/chat")
public class GaonSaathiRagController {

    private static final int MAX_QUESTION_LENGTH = 500;
    private static final int MAX_REQUESTS_PER_MINUTE = 20;
    private static final long WINDOW_MS = 60_000L;

    private final Map<String, RateWindow> rateLimits = new ConcurrentHashMap<>();

    private static class RateWindow {
        long windowStart;
        final AtomicInteger count = new AtomicInteger(0);
        RateWindow(long windowStart) { this.windowStart = windowStart; }
    }

    private boolean isRateLimited(String clientKey) {
        long now = System.currentTimeMillis();
        RateWindow window = rateLimits.compute(clientKey, (k, existing) -> {
            if (existing == null || now - existing.windowStart > WINDOW_MS) {
                return new RateWindow(now);
            }
            return existing;
        });
        return window.count.incrementAndGet() > MAX_REQUESTS_PER_MINUTE;
    }

    @Autowired
    private GaonSaathiRagService gaonSaathiRagService;

    @PostMapping("/gaonsaathi-rag")
    public ResponseEntity<GaonSaathiChatResponse> handleGaonSaathiChat(
            @RequestBody GaonSaathiChatRequest request,
            HttpServletRequest httpRequest) {

        String clientIp = httpRequest.getHeader("X-Forwarded-For");
        if (clientIp == null || clientIp.isBlank()) {
            clientIp = httpRequest.getRemoteAddr();
        } else {
            clientIp = clientIp.split(",")[0].trim();
        }

        if (isRateLimited(clientIp)) {
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).body(
                    new GaonSaathiChatResponse(
                            "बहुत अधिक अनुरोध भेजे गए हैं। कृपया एक मिनट बाद पुनः प्रयास करें।",
                            null, null, null
                    )
            );
        }

        if (request == null || request.getQuestion() == null || request.getQuestion().trim().isEmpty()) {
            GaonSaathiChatResponse errResp = new GaonSaathiChatResponse(
                    "Kshama kijiye, aapne koi sawal nahi pucha hai.",
                    null,
                    null,
                    null
            );
            return ResponseEntity.badRequest().body(errResp);
        }

        if (request.getQuestion().trim().length() > MAX_QUESTION_LENGTH) {
            return ResponseEntity.badRequest().body(
                    new GaonSaathiChatResponse(
                            "कृपया अपना सवाल 500 अक्षरों से कम रखें।",
                            null, null, null
                    )
            );
        }

        GaonSaathiChatResponse response = gaonSaathiRagService.processChat(request);
        return ResponseEntity.ok(response);
    }
}
