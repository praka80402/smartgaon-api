package com.smartgaon.ai.smartgaon_api.fertilizer.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "user_fertilizer_preferences", indexes = {
        @Index(name = "idx_fert_pref_user", columnList = "userId", unique = true)
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserFertilizerPreference {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private Long userId;

    @Column(columnDefinition = "TEXT")
    private String customPricesJson;

    @UpdateTimestamp
    private LocalDateTime updatedAt;
}
