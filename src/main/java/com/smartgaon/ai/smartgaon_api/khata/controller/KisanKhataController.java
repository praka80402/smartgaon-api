package com.smartgaon.ai.smartgaon_api.khata.controller;

import com.smartgaon.ai.smartgaon_api.khata.entity.KisanKhataEntry;
import com.smartgaon.ai.smartgaon_api.khata.entity.KisanKhataSettings;
import com.smartgaon.ai.smartgaon_api.khata.service.KisanKhataService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/kisan-mitra/khata")
@RequiredArgsConstructor
public class KisanKhataController {

    private final KisanKhataService khataService;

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

    @GetMapping
    public ResponseEntity<?> getKhata(
            Authentication authentication,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String season,
            @RequestParam(required = false) String crop) {
        Long userId = resolveUserId(authentication);
        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Unauthorized"));
        }
        return ResponseEntity.ok(khataService.getUserKhata(userId, page, size, type, season, crop));
    }

    @GetMapping("/export")
    public ResponseEntity<?> exportKhata(
            Authentication authentication,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String season,
            @RequestParam(required = false) String crop) {
        Long userId = resolveUserId(authentication);
        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Unauthorized"));
        }
        return ResponseEntity.ok(khataService.getExportEntries(userId, type, season, crop));
    }

    @PostMapping("/entries")
    public ResponseEntity<?> addEntry(Authentication authentication, @RequestBody Map<String, Object> body) {
        Long userId = resolveUserId(authentication);
        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Unauthorized"));
        }
        try {
            KisanKhataEntry saved = khataService.addEntry(userId, body);
            return ResponseEntity.status(HttpStatus.CREATED).body(saved);
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
        }
    }

    @DeleteMapping("/entries/{id}")
    public ResponseEntity<?> deleteEntry(Authentication authentication, @PathVariable Long id) {
        Long userId = resolveUserId(authentication);
        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Unauthorized"));
        }
        boolean deleted = khataService.deleteEntry(userId, id);
        if (!deleted) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(Map.of("deleted", true, "id", id));
    }

    @PutMapping("/kcc")
    public ResponseEntity<?> updateKcc(Authentication authentication, @RequestBody Map<String, Object> body) {
        Long userId = resolveUserId(authentication);
        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Unauthorized"));
        }
        Double limit = null;
        if (body.get("kccLimit") != null) {
            try {
                limit = Double.parseDouble(String.valueOf(body.get("kccLimit")));
            } catch (NumberFormatException ex) {
                return ResponseEntity.badRequest().body(Map.of("error", "Invalid kccLimit"));
            }
        }
        String dueDate = body.get("kccDueDate") != null ? String.valueOf(body.get("kccDueDate")) : "";
        KisanKhataSettings updated = khataService.updateKccSettings(userId, limit, dueDate);
        return ResponseEntity.ok(updated);
    }
}
