package com.smartgaon.ai.smartgaon_api.krishibazaar.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "krishi_bazaar_listings")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class KrishiBazaarListing {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "listing_type", nullable = false, length = 30)
    private String listingType; // CROP, LIVESTOCK, RENTAL

    @Column(nullable = false, length = 200)
    private String title;

    @Column(length = 100)
    private String category;

    @Column(length = 100)
    private String quantityOrAge;

    @Column(length = 160)
    private String specOrMilk;

    @Column(nullable = false, length = 80)
    private String price;

    @Column(length = 120)
    private String ownerName;

    @Column(name = "owner_user_id", length = 60)
    private String ownerUserId;

    @Column(length = 160)
    private String village;

    @Column(length = 30)
    private String phone;

    @Column(name = "images_json", columnDefinition = "TEXT")
    private String imagesJson;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
}
