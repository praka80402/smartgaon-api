package com.smartgaon.ai.smartgaon_api.plantdoctor.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
@Slf4j
public class PlantDoctorVisionService {

    private static final List<String> GEMINI_VISION_MODELS = List.of(
            "gemini-3.5-flash-lite",
            "gemini-3.5-flash",
            "gemini-flash-latest"
    );

    private static final Set<String> ALLOWED_MIME_TYPES = Set.of(
            "image/jpeg",
            "image/jpg",
            "image/png",
            "image/webp",
            "image/gif"
    );

    private static final int MAX_BASE64_LENGTH = 8 * 1024 * 1024; // ~6 MB decoded image

    @Value("${gemini.api.key:}")
    private String geminiApiKey;

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public PlantDoctorVisionService() {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(5000);
        factory.setReadTimeout(25000);
        this.restTemplate = new RestTemplate(factory);
    }

    /**
     * Analyzes a plant/crop image using Gemini Vision AI while keeping the API key server-side.
     */
    public JsonNode analyzeImage(String imageBase64, String mimeType, String targetCrop) {
        String key = geminiApiKey != null ? geminiApiKey.trim() : "";
        if (key.isEmpty()) {
            throw new IllegalStateException("Gemini API key is not configured on the server.");
        }
        if (imageBase64 == null || imageBase64.isBlank()) {
            throw new IllegalArgumentException("Image payload is required.");
        }

        String cleanBase64 = imageBase64.contains(",")
                ? imageBase64.substring(imageBase64.indexOf(',') + 1).trim()
                : imageBase64.trim();

        if (cleanBase64.length() > MAX_BASE64_LENGTH) {
            throw new IllegalArgumentException("Image size exceeds maximum allowed limit.");
        }

        String normalizedMime = (mimeType != null && ALLOWED_MIME_TYPES.contains(mimeType.toLowerCase().trim()))
                ? mimeType.toLowerCase().trim()
                : "image/jpeg";
        if ("image/jpg".equals(normalizedMime)) {
            normalizedMime = "image/jpeg";
        }

        String prompt = buildPrompt(targetCrop);

        Map<String, Object> requestBody = Map.of(
                "contents", List.of(
                        Map.of(
                                "parts", List.of(
                                        Map.of("text", prompt),
                                        Map.of(
                                                "inlineData", Map.of(
                                                        "mimeType", normalizedMime,
                                                        "data", cleanBase64
                                                )
                                        )
                                )
                        )
                ),
                "generationConfig", Map.of(
                        "temperature", 0.1,
                        "responseMimeType", "application/json"
                )
        );

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("x-goog-api-key", key);
        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);

        for (String modelName : GEMINI_VISION_MODELS) {
            String url = "https://generativelanguage.googleapis.com/v1beta/models/" + modelName + ":generateContent";
            try {
                ResponseEntity<String> response = restTemplate.postForEntity(url, entity, String.class);
                if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                    JsonNode root = objectMapper.readTree(response.getBody());
                    String candidateText = root.path("candidates")
                            .path(0)
                            .path("content")
                            .path("parts")
                            .path(0)
                            .path("text")
                            .asText("");

                    if (!candidateText.isBlank()) {
                        String cleanJson = candidateText
                                .replaceAll("(?i)```json", "")
                                .replace("```", "")
                                .trim();
                        return objectMapper.readTree(cleanJson);
                    }
                }
            } catch (HttpStatusCodeException ex) {
                log.warn("Gemini model {} returned HTTP {}", modelName, ex.getStatusCode().value());
            } catch (Exception ex) {
                log.warn("Gemini model {} call failed: {}", modelName, ex.getMessage());
            }
        }

        throw new RuntimeException("All Gemini Vision models are currently unavailable.");
    }

    private String buildPrompt(String targetCrop) {
        String cleanCrop = (targetCrop != null) ? targetCrop.replaceAll("[^a-zA-Z0-9_\\- ]", "").trim() : "auto";
        String targetCropHint = (!cleanCrop.isEmpty() && !"auto".equalsIgnoreCase(cleanCrop))
                ? "User selected target crop hint: \"" + cleanCrop + "\". IMPORTANT: Even with a crop hint, you MUST perform Step 1 botanical validation first — if the image is NOT a plant, leaf, fruit, stem, or agricultural crop, return \"isPlant\": false."
                : "Crop auto-detection is enabled.";

        return "You are a Senior Plant Pathologist and ICAR Agronomist for SmartGaon Kisan Mitra.\n"
                + "Examine this image with utmost precision.\n"
                + targetCropHint + "\n\n"
                + "CRITICAL FIRST STEP - PLANT VS NON-PLANT VALIDATION:\n"
                + "Check carefully if this image actually shows an agricultural plant, crop, plant leaf, plant disease, flower, fruit, vegetable, tree, crop stem, or agricultural specimen.\n"
                + "- If this image is NOT a plant, leaf, fruit, or agricultural crop (for example: human face, selfie, people, animal, pet, vehicle, car, bike, road, sky/landscape without close-up crop, computer, phone, electronic gadget, furniture, room, clothing, shoe, paper, currency, document, cooked dish/food, building, or any non-plant object):\n"
                + "  You MUST return JSON with \"isPlant\": false.\n"
                + "  Describe briefly what is actually in the image in \"detectedSubject_en\", \"detectedSubject_hi\", and \"detectedSubject_mr\" (e.g. \"People taking a selfie in front of a car\").\n"
                + "  Explain clearly why it cannot be diagnosed as a plant in \"notPlantReason_en\", \"notPlantReason_hi\", and \"notPlantReason_mr\".\n"
                + "  Set \"disease_en\", \"crop_en\", \"disease_hi\", \"crop_hi\", \"disease_mr\", \"crop_mr\" to \"\".\n\n"
                + "- ONLY if this image IS clearly a plant, leaf, crop, fruit, or agricultural specimen:\n"
                + "  You MUST return JSON with \"isPlant\": true.\n"
                + "  Identify:\n"
                + "  1. Exact Crop name (English, Hindi, Marathi)\n"
                + "  2. Exact Disease/Pest name (English, Hindi, Marathi)\n"
                + "  3. Severity level: \"critical\", \"high\", or \"moderate\"\n"
                + "  4. AI confidence (e.g. \"96.4%\")\n"
                + "  5. Necrosis/affected area percentage (integer 15 to 65)\n"
                + "  6. Diagnostic symptoms (English, Hindi, Marathi)\n"
                + "  7. Organic/biological treatments (English, Hindi, Marathi)\n"
                + "  8. Chemical fungicide/insecticide spray with exact dose (English, Hindi, Marathi)\n"
                + "  9. Home / Domestic remedies (zero cost farm remedies like sour buttermilk, cow urine, wood ash) (English, Hindi, Marathi)\n"
                + "  10. dosePerLiter numeric value (e.g. 0.5 or 2.0) and unit (\"ml\" or \"g\")\n"
                + "  11. estimatedCostInr integer estimate (typical Indian retail price in INR for the chemical/bio pack for 1 acre, e.g. 250 to 650)\n"
                + "  12. Precautions & ideal spray time (English, Hindi, Marathi)\n"
                + "  13. Single emoji icon (e.g. 🍆, 🍚, 🌾, 🍅, 🥔, 🌶️, 🧅, etc.)\n\n"
                + "Return ONLY valid JSON matching this schema without any backticks or markdown:\n"
                + "{\n"
                + "  \"isPlant\": true,\n"
                + "  \"detectedSubject_en\": \"string or null\",\n"
                + "  \"detectedSubject_hi\": \"string or null\",\n"
                + "  \"detectedSubject_mr\": \"string or null\",\n"
                + "  \"notPlantReason_en\": null,\n"
                + "  \"notPlantReason_hi\": null,\n"
                + "  \"notPlantReason_mr\": null,\n"
                + "  \"id\": \"gemini_diagnosis\",\n"
                + "  \"crop_en\": \"string\",\n"
                + "  \"crop_hi\": \"string\",\n"
                + "  \"crop_mr\": \"string\",\n"
                + "  \"disease_en\": \"string\",\n"
                + "  \"disease_hi\": \"string\",\n"
                + "  \"disease_mr\": \"string\",\n"
                + "  \"severityLevel\": \"critical\",\n"
                + "  \"severity_en\": \"Critical\",\n"
                + "  \"severity_hi\": \"अत्यधिक गंभीर (Critical)\",\n"
                + "  \"severity_mr\": \"अति तीव्र (Critical)\",\n"
                + "  \"confidence\": \"98.6%\",\n"
                + "  \"necrosisArea\": 32,\n"
                + "  \"symptoms_en\": \"string\",\n"
                + "  \"symptoms_hi\": \"string\",\n"
                + "  \"symptoms_mr\": \"string\",\n"
                + "  \"organic_en\": \"string\",\n"
                + "  \"organic_hi\": \"string\",\n"
                + "  \"organic_mr\": \"string\",\n"
                + "  \"chemical_en\": \"string\",\n"
                + "  \"chemical_hi\": \"string\",\n"
                + "  \"chemical_mr\": \"string\",\n"
                + "  \"home_en\": \"string\",\n"
                + "  \"home_hi\": \"string\",\n"
                + "  \"home_mr\": \"string\",\n"
                + "  \"dosePerLiter\": 1.0,\n"
                + "  \"unit\": \"ml\",\n"
                + "  \"estimatedCostInr\": 350,\n"
                + "  \"precautions_en\": \"string\",\n"
                + "  \"precautions_hi\": \"string\",\n"
                + "  \"precautions_mr\": \"string\",\n"
                + "  \"icon\": \"🍆\"\n"
                + "}";
    }
}
