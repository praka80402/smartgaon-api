package com.smartgaon.ai.smartgaon_api.veterinary.repository;

import com.smartgaon.ai.smartgaon_api.veterinary.entity.VeterinaryDoctor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface VeterinaryDoctorRepository extends JpaRepository<VeterinaryDoctor, Long> {

    @Query("""
            SELECT v FROM VeterinaryDoctor v
            WHERE v.status = 'APPROVED'
              AND v.isActive = true
              AND (:state IS NULL OR :state = '' OR UPPER(:state) = 'ALL'
                   OR UPPER(v.state) = UPPER(:state)
                   OR v.serviceScope = 'ALL_INDIA')
              AND (:district IS NULL OR :district = ''
                   OR UPPER(v.district) = UPPER(:district)
                   OR v.serviceScope = 'ALL_INDIA')
              AND (:search IS NULL OR :search = ''
                   OR LOWER(v.name) LIKE LOWER(CONCAT('%', :search, '%'))
                   OR LOWER(COALESCE(v.specialization, '')) LIKE LOWER(CONCAT('%', :search, '%'))
                   OR LOWER(COALESCE(v.district, '')) LIKE LOWER(CONCAT('%', :search, '%'))
                   OR LOWER(COALESCE(v.state, '')) LIKE LOWER(CONCAT('%', :search, '%')))
            ORDER BY v.serviceScope DESC, v.createdAt DESC
            """)
    List<VeterinaryDoctor> findApprovedDoctors(
            @Param("state") String state,
            @Param("district") String district,
            @Param("search") String search
    );

    List<VeterinaryDoctor> findBySubmittedByUserIdOrderByCreatedAtDesc(Long submittedByUserId);
}
