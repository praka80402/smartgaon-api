package com.smartgaon.ai.smartgaon_api.veterinary.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "veterinary_doctors", indexes = {
        @Index(name = "idx_vet_doc_status_state", columnList = "status, state, is_active"),
        @Index(name = "idx_vet_doc_submitted_user", columnList = "submitted_by_user_id")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VeterinaryDoctor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 160)
    private String name;

    @Column(length = 160)
    private String specialization;

    @Column(length = 160)
    private String qualification;

    @Column(name = "registration_number", length = 100)
    private String registrationNumber;

    @Column(nullable = false, length = 30)
    private String phone;

    @Column(length = 30)
    private String whatsapp;

    @Column(length = 160)
    private String email;

    @Column(nullable = false, length = 100)
    private String state;

    @Column(length = 100)
    private String district;

    @Column(name = "block_or_village", length = 160)
    private String blockOrVillage;

    @Column(length = 20)
    private String pincode;

    @Column(name = "clinic_address", length = 500)
    private String clinicAddress;

    @Column(name = "available_timings", length = 160)
    private String availableTimings;

    /** STATE or ALL_INDIA */
    @Column(name = "service_scope", nullable = false, length = 30)
    @Builder.Default
    private String serviceScope = "STATE";

    @Column(name = "photo_url", length = 500)
    private String photoUrl;

    /** PENDING, APPROVED, REJECTED */
    @Column(nullable = false, length = 30)
    @Builder.Default
    private String status = "APPROVED";

    @Column(name = "rejection_reason", length = 500)
    private String rejectionReason;

    @Column(name = "submitted_by_user_id")
    private Long submittedByUserId;

    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private Boolean isActive = true;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
