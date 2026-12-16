package com.smartgaon.ai.smartgaon_api.plantdoctor.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.smartgaon.ai.smartgaon_api.plantdoctor.dto.PlantDoctorAnalyzeRequest;
import com.smartgaon.ai.smartgaon_api.plantdoctor.entity.PlantDiagnosisRecord;
import com.smartgaon.ai.smartgaon_api.plantdoctor.repository.PlantDiagnosisRepository;
import com.smartgaon.ai.smartgaon_api.plantdoctor.service.PlantDoctorCatalogService;
import com.smartgaon.ai.smartgaon_api.plantdoctor.service.PlantDoctorVisionService;
import com.smartgaon.ai.smartgaon_api.s3.S3Service;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/kisan-mitra/plant-doctor")
@RequiredArgsConstructor
public class PlantDoctorController {

    private static final int MAX_PAGE_SIZE = 50;
    private static final int MAX_THUMBNAIL_CHARS = 300_000;

    private final PlantDoctorVisionService visionService;
    private final PlantDoctorCatalogService catalogService;
    private final PlantDiagnosisRepository diagnosisRepository;
    private final S3Service s3Service;

    /** GET /api/kisan-mitra/plant-doctor/catalog — crop/disease sample catalog from DB. */
    @GetMapping("/catalog")
    public ResponseEntity<Map<String, Object>> getDiseaseCatalog() {
        return ResponseEntity.ok(Map.of(
                "items", catalogService.getCatalog(),
                "synced", true
        ));
    }

    private Long resolveUserId(Authentication authentication) {
        if (authentication == null || authentication.getPrincipal() == null) {
            return null;
        }
        try {
            return Long.parseLong(String.valueOf(authentication.getPrincipal()));
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    /**
     * Authenticated endpoint (JWT required via SecurityConfig) that proxies
     * Plant Doctor image analysis to Gemini Vision without exposing any API key to the browser.
     */
    @PostMapping("/analyze")
    public ResponseEntity<?> analyzePlantImage(@RequestBody PlantDoctorAnalyzeRequest request) {
        if (request == null || request.getImageBase64() == null || request.getImageBase64().isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "imageBase64 is required"));
        }
        try {
            JsonNode result = visionService.analyzeImage(
                    request.getImageBase64(),
                    request.getMimeType(),
                    request.getTargetCrop()
            );
            return ResponseEntity.ok(result);
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
        } catch (IllegalStateException ex) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body(Map.of("error", "Plant Doctor AI service is not configured"));
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
                    .body(Map.of("error", "Unable to complete AI plant analysis right now"));
        }
    }

    /** List saved plant diagnoses for the logged-in user (paginated). */
    @GetMapping("/diagnoses")
    public ResponseEntity<?> listSavedDiagnoses(
            Authentication authentication,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Long userId = resolveUserId(authentication);
        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Unauthorized"));
        }
        int safePage = Math.max(0, page);
        int safeSize = Math.min(MAX_PAGE_SIZE, Math.max(1, size));
        Page<PlantDiagnosisRecord> paged = diagnosisRepository.findByUserIdOrderByCreatedAtDescIdDesc(
                userId, PageRequest.of(safePage, safeSize)
        );
        Map<String, Object> resp = new LinkedHashMap<>();
        resp.put("items", paged.getContent());
        resp.put("page", paged.getNumber());
        resp.put("totalElements", paged.getTotalElements());
        resp.put("totalPages", paged.getTotalPages());
        resp.put("hasNext", paged.hasNext());
        return ResponseEntity.ok(resp);
    }

    /** Save a plant diagnosis prescription for the logged-in user. */
    @PostMapping("/diagnoses")
    public ResponseEntity<?> saveDiagnosis(Authentication authentication, @RequestBody Map<String, Object> body) {
        Long userId = resolveUserId(authentication);
        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Unauthorized"));
        }

        String cropName = truncate(String.valueOf(body.getOrDefault("cropName", "")).trim(), 160);
        String diseaseName = truncate(String.valueOf(body.getOrDefault("diseaseName", "")).trim(), 240);
        if (cropName.isEmpty() || diseaseName.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "cropName and diseaseName are required"));
        }

        Double estimatedCost = null;
        if (body.get("estimatedCost") != null) {
            try {
                estimatedCost = Double.parseDouble(String.valueOf(body.get("estimatedCost")));
            } catch (NumberFormatException ignored) {}
        }

        String rawImage = body.get("image") != null ? String.valueOf(body.get("image")) : null;
        if (rawImage != null && rawImage.startsWith("data:image/")) {
            try {
                rawImage = s3Service.uploadBase64File(rawImage, "plant_doctor");
            } catch (Exception e) {
                rawImage = null;
            }
        } else if (rawImage != null && (rawImage.startsWith("blob:") || rawImage.length() > MAX_THUMBNAIL_CHARS)) {
            rawImage = null;
        }

        PlantDiagnosisRecord record = PlantDiagnosisRecord.builder()
                .userId(userId)
                .dateStr(truncate(String.valueOf(body.getOrDefault("dateStr", "")).trim(), 60))
                .cropName(cropName)
                .cropIcon(truncate(String.valueOf(body.getOrDefault("cropIcon", "🌱")).trim(), 20))
                .diseaseName(diseaseName)
                .severity(truncate(String.valueOf(body.getOrDefault("severity", "")).trim(), 80))
                .severityLevel(truncate(String.valueOf(body.getOrDefault("severityLevel", "critical")).trim(), 30))
                .confidence(truncate(String.valueOf(body.getOrDefault("confidence", "")).trim(), 30))
                .selectedTab(truncate(String.valueOf(body.getOrDefault("selectedTab", "chemical")).trim(), 30))
                .recommendedOption(truncate(String.valueOf(body.getOrDefault("recommendedOption", "")).trim(), 1000))
                .chemical(truncate(String.valueOf(body.getOrDefault("chemical", "")).trim(), 1000))
                .organic(truncate(String.valueOf(body.getOrDefault("organic", "")).trim(), 1000))
                .domestic(truncate(String.valueOf(body.getOrDefault("domestic", "")).trim(), 1000))
                .tankDose(truncate(String.valueOf(body.getOrDefault("tankDose", "")).trim(), 120))
                .estimatedCost(estimatedCost)
                .imageUrl(rawImage)
                .build();

        return ResponseEntity.status(HttpStatus.CREATED).body(diagnosisRepository.save(record));
    }

    /** Delete a single saved diagnosis owned by the logged-in user. */
    @DeleteMapping("/diagnoses/{id}")
    public ResponseEntity<?> deleteDiagnosis(Authentication authentication, @PathVariable Long id) {
        Long userId = resolveUserId(authentication);
        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Unauthorized"));
        }
        return diagnosisRepository.findByIdAndUserId(id, userId)
                .map(rec -> {
                    diagnosisRepository.delete(rec);
                    return ResponseEntity.ok(Map.of("deleted", true, "id", id));
                })
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    /** Clear all saved diagnoses for the logged-in user. */
    @DeleteMapping("/diagnoses")
    @Transactional
    public ResponseEntity<?> clearAllDiagnoses(Authentication authentication) {
        Long userId = resolveUserId(authentication);
        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Unauthorized"));
        }
        diagnosisRepository.deleteByUserId(userId);
        return ResponseEntity.ok(Map.of("cleared", true));
    }

    private String truncate(String s, int maxLen) {
        if (s == null) return "";
        return s.length() > maxLen ? s.substring(0, maxLen) : s;
    }
}
