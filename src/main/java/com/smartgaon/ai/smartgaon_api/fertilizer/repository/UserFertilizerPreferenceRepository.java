package com.smartgaon.ai.smartgaon_api.fertilizer.repository;

import com.smartgaon.ai.smartgaon_api.fertilizer.entity.UserFertilizerPreference;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

public interface UserFertilizerPreferenceRepository extends JpaRepository<UserFertilizerPreference, Long> {
    Optional<UserFertilizerPreference> findByUserId(Long userId);

    @Transactional
    void deleteByUserId(Long userId);
}
