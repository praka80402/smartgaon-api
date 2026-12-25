package com.smartgaon.ai.smartgaon_api.krishibazaar.controller;

import com.smartgaon.ai.smartgaon_api.krishibazaar.entity.KrishiBazaarListing;
import com.smartgaon.ai.smartgaon_api.krishibazaar.repository.KrishiBazaarListingRepository;
import com.smartgaon.ai.smartgaon_api.s3.S3Service;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/krishi-bazaar")
@RequiredArgsConstructor
public class KrishiBazaarController {

    private final S3Service s3Service;
    private final KrishiBazaarListingRepository listingRepository;

    @GetMapping("/listings")
    public ResponseEntity<Map<String, Object>> getListings(@RequestParam(required = false) String type) {
        List<KrishiBazaarListing> items = (type != null && !type.isBlank())
                ? listingRepository.findByListingTypeOrderByCreatedAtDesc(type.trim().toUpperCase())
                : listingRepository.findAllByOrderByCreatedAtDesc();
        return ResponseEntity.ok(Map.of("items", items));
    }

    @PostMapping("/listings")
    public ResponseEntity<?> createListing(@RequestBody Map<String, Object> body) {
        String listingType = String.valueOf(body.getOrDefault("listingType", "")).trim().toUpperCase();
        String title = String.valueOf(body.getOrDefault("title", "")).trim();
        String price = String.valueOf(body.getOrDefault("price", "")).trim();
        if (listingType.isEmpty() || title.isEmpty() || price.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "listingType, title, and price are required"));
        }
        KrishiBazaarListing saved = listingRepository.save(KrishiBazaarListing.builder()
                .listingType(listingType)
                .title(title)
                .category(String.valueOf(body.getOrDefault("category", "")))
                .quantityOrAge(String.valueOf(body.getOrDefault("quantityOrAge", "")))
                .specOrMilk(String.valueOf(body.getOrDefault("specOrMilk", "")))
                .price(price)
                .ownerName(String.valueOf(body.getOrDefault("ownerName", "")))
                .ownerUserId(String.valueOf(body.getOrDefault("ownerUserId", "")))
                .village(String.valueOf(body.getOrDefault("village", "")))
                .phone(String.valueOf(body.getOrDefault("phone", "")))
                .imagesJson(String.valueOf(body.getOrDefault("imagesJson", "[]")))
                .build());
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @PostMapping("/upload-images")
    public ResponseEntity<?> uploadImages(@RequestParam("files") MultipartFile[] files) {
        if (files == null || files.length < 2 || files.length > 5) {
            return ResponseEntity.badRequest().body(Map.of("error", "Please upload between 2 and 5 images"));
        }
        List<String> urls = new ArrayList<>();
        try {
            for (MultipartFile file : files) {
                if (file != null && !file.isEmpty()) {
                    urls.add(s3Service.uploadFile(file));
                }
            }
            return ResponseEntity.ok(Map.of("urls", urls));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(Map.of("error", "Failed to upload images to S3"));
        }
    }
}
