package com.smartgaon.ai.smartgaon_api.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.time.Duration;
import java.util.Locale;

@Service
public class WeatherService {

    private static final Duration WEATHER_CACHE_TTL = Duration.ofMinutes(15);

    @Value("${openweather.api.key}")
    private String apiKey;

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final StringRedisTemplate redisTemplate;

    public WeatherService(ObjectProvider<StringRedisTemplate> redisProvider) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(5000);
        factory.setReadTimeout(10000);
        this.restTemplate = new RestTemplate(factory);
        this.redisTemplate = redisProvider.getIfAvailable();
    }

    /**
     * Fetch weather data from OpenWeatherMap (/forecast endpoint) by coordinates,
     * cached in Redis for 15 minutes using rounded coordinates (~1.1 km grid).
     */
    public JsonNode getWeatherData(double lat, double lon) {
        String cacheKey = String.format(Locale.ROOT, "weather:forecast:coord:%.2f:%.2f", lat, lon);
        JsonNode cached = readFromCache(cacheKey);
        if (cached != null) {
            return cached;
        }

        String url = String.format(
                Locale.ROOT,
                "https://api.openweathermap.org/data/2.5/forecast?lat=%f&lon=%f&units=metric&appid=%s",
                lat, lon, apiKey.trim()
        );
        return fetchAndCacheForecast(url, cacheKey);
    }

    /**
     * Fetch weather data from OpenWeatherMap (/forecast endpoint) by city/district name,
     * cached in Redis for 15 minutes.
     */
    public JsonNode getWeatherDataByCity(String city) {
        String cleanCity = city.trim();
        String cacheKey = "weather:forecast:city:" + cleanCity.toLowerCase(Locale.ROOT);
        JsonNode cached = readFromCache(cacheKey);
        if (cached != null) {
            return cached;
        }

        String query = cleanCity.contains(",") ? cleanCity : cleanCity + ",IN";
        String url = UriComponentsBuilder
                .fromHttpUrl("https://api.openweathermap.org/data/2.5/forecast")
                .queryParam("q", query)
                .queryParam("units", "metric")
                .queryParam("appid", apiKey.trim())
                .toUriString();
        try {
            return fetchAndCacheForecast(url, cacheKey);
        } catch (HttpClientErrorException.NotFound e) {
            if (!cleanCity.contains(",")) {
                String fallbackUrl = UriComponentsBuilder
                        .fromHttpUrl("https://api.openweathermap.org/data/2.5/forecast")
                        .queryParam("q", cleanCity)
                        .queryParam("units", "metric")
                        .queryParam("appid", apiKey.trim())
                        .toUriString();
                return fetchAndCacheForecast(fallbackUrl, cacheKey);
            }
            throw e;
        }
    }

    private JsonNode readFromCache(String key) {
        if (redisTemplate == null) return null;
        try {
            String raw = redisTemplate.opsForValue().get(key);
            if (raw != null && !raw.isBlank()) {
                return objectMapper.readTree(raw);
            }
        } catch (Exception ex) {
            System.err.println("⚠️ Weather Redis read skipped: " + ex.getMessage());
        }
        return null;
    }

    private void writeToCache(String key, String body) {
        if (redisTemplate == null || body == null || body.isBlank()) return;
        try {
            redisTemplate.opsForValue().set(key, body, WEATHER_CACHE_TTL);
        } catch (Exception ex) {
            System.err.println("⚠️ Weather Redis write skipped: " + ex.getMessage());
        }
    }

    private JsonNode fetchAndCacheForecast(String url, String cacheKey) {
        try {
            ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);
            String body = response.getBody();
            JsonNode tree = objectMapper.readTree(body);
            writeToCache(cacheKey, body);
            return tree;
        } catch (HttpClientErrorException e) {
            System.err.println("❌ Weather API Error: " + e.getStatusCode() + " - " + e.getResponseBodyAsString());
            throw e;
        } catch (Exception e) {
            System.err.println("⚠️ Unexpected Weather Error: " + e.getMessage());
            throw new RuntimeException("Weather fetch failed", e);
        }
    }

    /**
     * Detect potential disasters in next few forecast slots (next ~4 forecast entries = 12 hours)
     */
    public boolean checkForDisaster(JsonNode weatherData) {
        JsonNode list = weatherData.path("list");
        if (list.isMissingNode() || list.size() == 0) {
            return false;
        }

        for (int i = 0; i < Math.min(list.size(), 4); i++) { // Next ~12 hours (4x3h intervals)
            JsonNode forecast = list.get(i);
            double wind = forecast.path("wind").path("speed").asDouble();
            double rain = forecast.path("rain").path("3h").asDouble(0);
            String desc = forecast.path("weather").get(0).path("description").asText("").toLowerCase();

            if (wind > 60 || rain > 20 || desc.contains("storm") || desc.contains("cyclone") || desc.contains("rain")) {
                System.out.println("⚠️ Potential disaster detected: " + desc + " | wind=" + wind + " | rain=" + rain);
                return true;
            }
        }
        return false;
    }
}
