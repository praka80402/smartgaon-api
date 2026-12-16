package com.smartgaon.ai.smartgaon_api.plantdoctor.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "plant_disease_catalog", indexes = {
        @Index(name = "idx_plant_disease_key", columnList = "diseaseKey", unique = true),
        @Index(name = "idx_plant_disease_cat", columnList = "category")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PlantDiseaseCatalog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 80)
    private String diseaseKey;

    @Column(nullable = false, length = 50)
    private String targetCropId;

    @Column(nullable = false, length = 40)
    private String category;

    @Column(length = 16)
    private String icon;

    @Column(nullable = false, length = 160)
    private String cropEn;

    @Column(nullable = false, length = 160)
    private String cropHi;

    @Column(length = 160)
    private String cropMr;

    @Column(nullable = false, length = 220)
    private String diseaseEn;

    @Column(nullable = false, length = 220)
    private String diseaseHi;

    @Column(length = 220)
    private String diseaseMr;

    @Column(nullable = false, length = 30)
    private String severityLevel;

    @Column(length = 80)
    private String severityEn;

    @Column(length = 80)
    private String severityHi;

    @Column(length = 80)
    private String severityMr;

    private Double dosePerLiter;

    @Column(length = 16)
    private String unit;

    private Integer estimatedCostInr;

    @Column(columnDefinition = "TEXT")
    private String symptomsEn;
    @Column(columnDefinition = "TEXT")
    private String symptomsHi;
    @Column(columnDefinition = "TEXT")
    private String symptomsMr;

    @Column(columnDefinition = "TEXT")
    private String organicEn;
    @Column(columnDefinition = "TEXT")
    private String organicHi;
    @Column(columnDefinition = "TEXT")
    private String organicMr;

    @Column(columnDefinition = "TEXT")
    private String chemicalEn;
    @Column(columnDefinition = "TEXT")
    private String chemicalHi;
    @Column(columnDefinition = "TEXT")
    private String chemicalMr;

    @Column(columnDefinition = "TEXT")
    private String homeEn;
    @Column(columnDefinition = "TEXT")
    private String homeHi;
    @Column(columnDefinition = "TEXT")
    private String homeMr;

    @Column(columnDefinition = "TEXT")
    private String precautionsEn;
    @Column(columnDefinition = "TEXT")
    private String precautionsHi;
    @Column(columnDefinition = "TEXT")
    private String precautionsMr;

    @Builder.Default
    private Boolean active = true;

    private Integer sortOrder;

    @UpdateTimestamp
    private LocalDateTime updatedAt;
}
