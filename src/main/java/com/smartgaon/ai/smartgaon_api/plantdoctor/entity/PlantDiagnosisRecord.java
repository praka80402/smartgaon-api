package com.smartgaon.ai.smartgaon_api.plantdoctor.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "plant_diagnoses", indexes = {
        @Index(name = "idx_plant_diag_user_created", columnList = "user_id, created_at")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PlantDiagnosisRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "date_str", length = 60)
    private String dateStr;

    @Column(name = "crop_name", nullable = false, length = 160)
    private String cropName;

    @Column(name = "crop_icon", length = 20)
    private String cropIcon;

    @Column(name = "disease_name", nullable = false, length = 240)
    private String diseaseName;

    @Column(length = 80)
    private String severity;

    @Column(name = "severity_level", length = 30)
    private String severityLevel;

    @Column(length = 30)
    private String confidence;

    @Column(name = "selected_tab", length = 30)
    private String selectedTab;

    @Column(name = "recommended_option", length = 1000)
    private String recommendedOption;

    @Column(length = 1000)
    private String chemical;

    @Column(length = 1000)
    private String organic;

    @Column(length = 1000)
    private String domestic;

    @Column(name = "tank_dose", length = 120)
    private String tankDose;

    @Column(name = "estimated_cost")
    private Double estimatedCost;

    @JsonProperty("image")
    @Lob
    @Column(name = "image_url", columnDefinition = "MEDIUMTEXT")
    private String imageUrl;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
}
