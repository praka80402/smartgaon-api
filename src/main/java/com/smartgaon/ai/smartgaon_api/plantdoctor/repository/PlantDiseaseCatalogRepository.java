package com.smartgaon.ai.smartgaon_api.plantdoctor.repository;

import com.smartgaon.ai.smartgaon_api.plantdoctor.entity.PlantDiseaseCatalog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PlantDiseaseCatalogRepository extends JpaRepository<PlantDiseaseCatalog, Long> {
    List<PlantDiseaseCatalog> findByActiveTrueOrderBySortOrderAscIdAsc();
    Optional<PlantDiseaseCatalog> findByDiseaseKey(String diseaseKey);
}
