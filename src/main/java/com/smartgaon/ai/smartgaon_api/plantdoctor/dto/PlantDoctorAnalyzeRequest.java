package com.smartgaon.ai.smartgaon_api.plantdoctor.dto;

import lombok.Data;

@Data
public class PlantDoctorAnalyzeRequest {
    private String imageBase64;
    private String mimeType;
    private String targetCrop;
}
