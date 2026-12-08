package com.hospital.quality.repository;

import com.hospital.quality.entity.QualityRule;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface QualityRuleRepository extends JpaRepository<QualityRule, UUID> {

    Optional<QualityRule> findByRuleCode(String ruleCode);

    boolean existsByRuleCode(String ruleCode);

    List<QualityRule> findAllByOrderByCreatedAtDesc();

    List<QualityRule> findAllByEnabledTrueOrderByRuleCodeAsc();
}
