package com.smartgaon.ai.smartgaon_api.khata.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "kisan_khata_entries", indexes = {
        @Index(name = "idx_khata_user_date", columnList = "user_id, entry_date")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class KisanKhataEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @JsonProperty("date")
    @Column(name = "entry_date", nullable = false, length = 20)
    private String entryDate;

    @Column(nullable = false, length = 120)
    private String crop;

    @Column(nullable = false, length = 30)
    private String season;

    @Column(nullable = false, length = 20)
    private String type; // "expense" or "income"

    @Column(nullable = false, length = 80)
    private String category;

    @Column(nullable = false)
    private Double amount;

    @Column(length = 500)
    private String note;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
}
