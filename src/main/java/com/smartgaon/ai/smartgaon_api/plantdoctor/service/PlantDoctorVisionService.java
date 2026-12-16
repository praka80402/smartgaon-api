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

    private static final List<String> DEFAULT_GEMINI_VISION_MODELS = List.of(
            "gemini-3.5-flash",
            "gemini-3.5-flash-lite",
            "gemini-flash-lite-latest"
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

    @Value("${gemini.vision.models:gemini-3.5-flash,gemini-3.5-flash-lite,gemini-flash-lite-latest}")
    private String configuredVisionModels;

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper = new ObjectMapper();

    private List<String> resolveVisionModels() {
        if (configuredVisionModels == null || configuredVisionModels.isBlank()) {
            return DEFAULT_GEMINI_VISION_MODELS;
        }
        List<String> parsed = java.util.Arrays.stream(configuredVisionModels.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toList();
        return parsed.isEmpty() ? DEFAULT_GEMINI_VISION_MODELS : parsed;
    }

    public PlantDoctorVisionService() {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(5000);
        factory.setReadTimeout(18000);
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

        for (String modelName : resolveVisionModels()) {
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
                + "Examine this image carefully from first principles based purely on visible botanical details.\n"
                + targetCropHint + "\n\n"
                + "CRITICAL STEP 1 - PLANT VS NON-PLANT VALIDATION:\n"
                + "Check if this image actually shows a plant, crop, leaf, stem, flower, fruit, vegetable, seedling, or farm crop canopy.\n"
                + "- Ignore small incidental background elements if a plant/crop is clearly the primary subject, BUT if the primary subject is NOT a plant/crop (e.g., people/selfie, animal/pet, car/vehicle, road/sky landscape, screen/UI screenshot, document, building, furniture, cooked meal, or object):\n"
                + "  Return JSON with \"isPlant\": false.\n"
                + "  Describe briefly what is actually visible in \"detectedSubject_en\", \"detectedSubject_hi\", and \"detectedSubject_mr\".\n"
                + "  Explain why it cannot be diagnosed as a plant in \"notPlantReason_en\", \"notPlantReason_hi\", and \"notPlantReason_mr\".\n"
                + "  Set \"isHealthy\": false, \"disease_en\": \"\", \"crop_en\": \"\", \"disease_hi\": \"\", \"crop_hi\": \"\", \"disease_mr\": \"\", \"crop_mr\": \"\".\n\n"
                + "- ONLY if this image IS clearly a plant, leaf, crop, or fruit:\n"
                + "  Return JSON with \"isPlant\": true.\n"
                + "  First check whether the plant is HEALTHY or DISEASED/PEST-AFFECTED:\n"
                + "  * If the leaves/plant look healthy with no disease lesions, spots, rot, curl, blight, or pest damage:\n"
                + "    Set \"isHealthy\": true, \"severityLevel\": \"healthy\", \"necrosisArea\": 0, \"estimatedCostInr\": 0, \"dosePerLiter\": 0,\n"
                + "    \"disease_en\": \"Healthy Plant (No Disease Detected)\", \"disease_hi\": \"स्वस्थ पौधा (कोई रोग नहीं)\", \"disease_mr\": \"निरोगी पीक (रोग आढळला नाही)\",\n"
                + "    \"severity_en\": \"Healthy\", \"severity_hi\": \"स्वस्थ (Healthy)\", \"severity_mr\": \"निरोगी (Healthy)\",\n"
                + "    and provide preventive/nutrition care tips in organic/chemical/home fields (no toxic fungicides).\n"
                + "  * If a visible disease, nutrient deficiency, or pest injury IS present, set \"isHealthy\": false and identify:\n"
                + "    1. Exact Crop name visible in the photo (English, Hindi, Marathi)\n"
                + "    2. Exact Disease/Deficiency/Pest name matching the visible lesions/spots/curls (English, Hindi, Marathi)\n"
                + "    3. Severity level: \"critical\", \"high\", or \"moderate\"\n"
                + "    4. Realistic AI confidence percentage string (e.g. \"94.2%\")\n"
                + "    5. Visible affected/necrotic area percentage integer (5 to 75; 0 if healthy)\n"
                + "    6. Specific observed visual symptoms (spot color, rings, curl, powder, insect) in English, Hindi, Marathi\n"
                + "    7. Organic/biological treatments (English, Hindi, Marathi)\n"
                + "    8. Recommended ICAR scientific chemical spray & exact dose (English, Hindi, Marathi)\n"
                + "    9. Home / Domestic farm remedies (English, Hindi, Marathi)\n"
                + "    10. dosePerLiter numeric value (e.g. 1.5 or 2.0) and unit (\"ml\" or \"g\")\n"
                + "    11. estimatedCostInr integer estimate (typical Indian retail cost in INR for 1 acre pack, e.g. 250 to 650; 0 if healthy)\n"
                + "    12. Precautions & ideal spray time (English, Hindi, Marathi)\n"
                + "    13. Single matching emoji icon (e.g. 🌱, 🍅, 🥔, 🌾, 🍚, 🍆, 🌶️, 🧅, 🥭)\n\n"
                + "Return ONLY valid JSON matching this schema without markdown backticks:\n"
                + "{\n"
                + "  \"isPlant\": true,\n"
                + "  \"isHealthy\": false,\n"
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
                + "  \"confidence\": \"94.5%\",\n"
                + "  \"necrosisArea\": 28,\n"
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
                + "  \"dosePerLiter\": 1.5,\n"
                + "  \"unit\": \"ml\",\n"
                + "  \"estimatedCostInr\": 350,\n"
                + "  \"precautions_en\": \"string\",\n"
                + "  \"precautions_hi\": \"string\",\n"
                + "  \"precautions_mr\": \"string\",\n"
                + "  \"icon\": \"🌱\"\n"
                + "}";
    }
}
