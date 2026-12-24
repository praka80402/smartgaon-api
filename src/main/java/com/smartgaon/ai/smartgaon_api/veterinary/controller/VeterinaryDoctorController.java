package com.smartgaon.ai.smartgaon_api.veterinary.controller;

import com.smartgaon.ai.smartgaon_api.s3.S3Service;
import com.smartgaon.ai.smartgaon_api.veterinary.entity.VeterinaryDoctor;
import com.smartgaon.ai.smartgaon_api.veterinary.repository.VeterinaryDoctorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/kisan-mitra/veterinary-doctors")
@RequiredArgsConstructor
public class VeterinaryDoctorController {

    private final VeterinaryDoctorRepository repository;
    private final S3Service s3Service;

    @Value("${app.vet.s3-folder:veterinary_doctors}")
    private String vetS3Folder;

    @Value("${app.vet.default-request-status:PENDING}")
    private String defaultRequestStatus;

    @Value("${app.vet.default-service-scope:STATE}")
    private String defaultServiceScope;

    private Long resolveUserId(Authentication authentication) {
        if (authentication == null || authentication.getPrincipal() == null) {
            return null;
        }
        try {
            return Long.parseLong(authentication.getName());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static String str(Map<String, Object> body, String key) {
        Object val = body.get(key);
        return val == null ? "" : String.valueOf(val).trim();
    }

    /** GET /api/kisan-mitra/veterinary-doctors?state=...&district=...&search=... */
    @GetMapping
    public ResponseEntity<Map<String, Object>> listApprovedDoctors(
            @RequestParam(required = false) String state,
            @RequestParam(required = false) String district,
            @RequestParam(required = false) String search
    ) {
        List<VeterinaryDoctor> items = repository.findApprovedDoctors(state, district, search);
        return ResponseEntity.ok(Map.of("items", items, "total", items.size()));
    }

    /** POST /api/kisan-mitra/veterinary-doctors/request — User requests to add a vet doctor (PENDING). */
    @PostMapping("/request")
    public ResponseEntity<?> requestDoctor(Authentication authentication, @RequestBody Map<String, Object> body) {
        Long userId = resolveUserId(authentication);
        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Unauthorized"));
        }

        String name = str(body, "name");
        String phone = str(body, "phone");
        String state = str(body, "state");
        if (name.isEmpty() || phone.isEmpty() || state.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "name, phone, and state are required"));
        }

        String photoUrl = str(body, "photoUrl");
        if (photoUrl.startsWith("data:image/")) {
            try {
                photoUrl = s3Service.uploadBase64File(photoUrl, vetS3Folder);
            } catch (Exception e) {
                photoUrl = "";
            }
        }

        String scope = str(body, "serviceScope").toUpperCase();
        if (!"ALL_INDIA".equals(scope)) {
            scope = defaultServiceScope;
        }

        VeterinaryDoctor doc = VeterinaryDoctor.builder()
                .name(name)
                .specialization(str(body, "specialization"))
                .qualification(str(body, "qualification"))
                .registrationNumber(str(body, "registrationNumber"))
                .phone(phone)
                .whatsapp(str(body, "whatsapp").isEmpty() ? phone : str(body, "whatsapp"))
                .email(str(body, "email"))
                .state(state)
                .district(str(body, "district"))
                .blockOrVillage(str(body, "blockOrVillage"))
                .pincode(str(body, "pincode"))
                .clinicAddress(str(body, "clinicAddress"))
                .availableTimings(str(body, "availableTimings"))
                .serviceScope(scope)
                .photoUrl(photoUrl.isEmpty() ? null : photoUrl)
                .status(defaultRequestStatus)
                .submittedByUserId(userId)
                .isActive(true)
                .build();

        return ResponseEntity.status(HttpStatus.CREATED).body(repository.save(doc));
    }

    /** GET /api/kisan-mitra/veterinary-doctors/my-requests — User's own submitted requests. */
    @GetMapping("/my-requests")
    public ResponseEntity<?> myRequests(Authentication authentication) {
        Long userId = resolveUserId(authentication);
        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Unauthorized"));
        }
        return ResponseEntity.ok(Map.of("items", repository.findBySubmittedByUserIdOrderByCreatedAtDesc(userId)));
    }
}
