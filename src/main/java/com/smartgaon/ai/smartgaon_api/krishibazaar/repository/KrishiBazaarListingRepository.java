package com.smartgaon.ai.smartgaon_api.krishibazaar.repository;

import com.smartgaon.ai.smartgaon_api.krishibazaar.entity.KrishiBazaarListing;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface KrishiBazaarListingRepository extends JpaRepository<KrishiBazaarListing, Long> {
    List<KrishiBazaarListing> findByListingTypeOrderByCreatedAtDesc(String listingType);
    List<KrishiBazaarListing> findAllByOrderByCreatedAtDesc();
}
