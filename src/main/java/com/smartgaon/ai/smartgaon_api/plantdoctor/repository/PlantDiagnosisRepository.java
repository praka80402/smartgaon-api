package com.smartgaon.ai.smartgaon_api.plantdoctor.repository;

import com.smartgaon.ai.smartgaon_api.plantdoctor.entity.PlantDiagnosisRecord;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PlantDiagnosisRepository extends JpaRepository<PlantDiagnosisRecord, Long> {
    Page<PlantDiagnosisRecord> findByUserIdOrderByCreatedAtDescIdDesc(Long userId, Pageable pageable);
    Optional<PlantDiagnosisRecord> findByIdAndUserId(Long id, Long userId);
    void deleteByUserId(Long userId);
}
