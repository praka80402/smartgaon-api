package com.smartgaon.ai.smartgaon_api.khata.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "kisan_khata_settings")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class KisanKhataSettings {

    @Id
    @Column(name = "user_id")
    private Long userId;

    @Column(name = "kcc_limit", nullable = false)
    private Double kccLimit;

    @Column(name = "kcc_due_date", length = 60)
    private String kccDueDate;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
