package com.smartgaon.ai.smartgaon_api.controller;



import com.fasterxml.jackson.databind.JsonNode;
import com.smartgaon.ai.smartgaon_api.service.WeatherService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/weather")
// @CrossOrigin(origins = "*")
public class WeatherController {

    @Autowired
    private WeatherService weatherService;

    @GetMapping
    public ResponseEntity<JsonNode> getWeather(
            @RequestParam(required = false) Double lat,
            @RequestParam(required = false) Double lon,
            @RequestParam(required = false) String city) {
        if (city != null && !city.isBlank()) {
            return ResponseEntity.ok(weatherService.getWeatherDataByCity(city));
        }
        if (lat == null || lon == null) {
            return ResponseEntity.badRequest().build();
        }
        JsonNode data = weatherService.getWeatherData(lat, lon);
        return ResponseEntity.ok(data);
    }
}

