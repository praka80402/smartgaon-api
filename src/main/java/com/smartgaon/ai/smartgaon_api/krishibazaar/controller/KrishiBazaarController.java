package com.smartgaon.ai.smartgaon_api.krishibazaar.controller;

import com.smartgaon.ai.smartgaon_api.s3.S3Service;
import lombok.RequiredArgsConstructor;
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
