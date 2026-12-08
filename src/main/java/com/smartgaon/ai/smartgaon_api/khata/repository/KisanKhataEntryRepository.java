package com.smartgaon.ai.smartgaon_api.khata.repository;

import com.smartgaon.ai.smartgaon_api.khata.entity.KisanKhataEntry;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface KisanKhataEntryRepository extends JpaRepository<KisanKhataEntry, Long> {

    Optional<KisanKhataEntry> findByIdAndUserId(Long id, Long userId);

    @Query("SELECT e FROM KisanKhataEntry e WHERE e.userId = :userId " +
           "AND (:type IS NULL OR LOWER(e.type) = LOWER(:type)) " +
           "AND (:season IS NULL OR LOWER(e.season) = LOWER(:season)) " +
           "AND (:crop IS NULL OR LOWER(e.crop) = LOWER(:crop)) " +
           "ORDER BY e.entryDate DESC, e.id DESC")
    Page<KisanKhataEntry> findFilteredEntries(
            @Param("userId") Long userId,
            @Param("type") String type,
            @Param("season") String season,
            @Param("crop") String crop,
            Pageable pageable
    );

    @Query("SELECT COALESCE(SUM(e.amount), 0) FROM KisanKhataEntry e WHERE e.userId = :userId " +
           "AND LOWER(e.type) = LOWER(:targetType) " +
           "AND (:season IS NULL OR LOWER(e.season) = LOWER(:season)) " +
           "AND (:crop IS NULL OR LOWER(e.crop) = LOWER(:crop))")
    Double sumAmountByFilter(
            @Param("userId") Long userId,
            @Param("targetType") String targetType,
            @Param("season") String season,
            @Param("crop") String crop
    );

    @Query("SELECT DISTINCT e.crop FROM KisanKhataEntry e WHERE e.userId = :userId ORDER BY e.crop ASC")
    List<String> findDistinctCropsByUserId(@Param("userId") Long userId);
}
