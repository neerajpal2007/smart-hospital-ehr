package com.hospital.quality.config;

import com.hospital.quality.entity.QualityRule;
import com.hospital.quality.enums.QualityRuleCategory;
import com.hospital.quality.enums.QualityRuleSeverity;
import com.hospital.quality.repository.QualityRuleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Component
@RequiredArgsConstructor
public class QualityRuleInitializer implements ApplicationRunner {

    private final QualityRuleRepository repository;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        List<QualityRule> defaults = List.of(
            rule("PATIENT_DOB_MISSING", "Patient date of birth completeness",
                "Checks whether patient date of birth is recorded.",
                QualityRuleCategory.COMPLETENESS, QualityRuleSeverity.MEDIUM, "PATIENT"),
            rule("PATIENT_GENDER_MISSING", "Patient gender completeness",
                "Checks whether patient gender is recorded.",
                QualityRuleCategory.COMPLETENESS, QualityRuleSeverity.LOW, "PATIENT"),
            rule("PATIENT_PHONE_MISSING", "Patient phone completeness",
                "Checks whether patient phone is recorded.",
                QualityRuleCategory.COMPLETENESS, QualityRuleSeverity.LOW, "PATIENT"),
            rule("DIAGNOSIS_CODE_MISSING", "Diagnosis code completeness",
                "Checks whether each diagnosis has a code.",
                QualityRuleCategory.COMPLETENESS, QualityRuleSeverity.HIGH, "DIAGNOSIS"),
            rule("DIAGNOSIS_DISPLAY_MISSING", "Diagnosis display completeness",
                "Checks whether each diagnosis has a display name.",
                QualityRuleCategory.COMPLETENESS, QualityRuleSeverity.HIGH, "DIAGNOSIS"),
            rule("OBSERVATION_UNIT_MISSING", "Observation unit completeness",
                "Checks whether each observation has a unit.",
                QualityRuleCategory.COMPLETENESS, QualityRuleSeverity.MEDIUM, "OBSERVATION"),
            rule("OBSERVATION_TIME_MISSING", "Observation timestamp completeness",
                "Checks whether each observation has a measurement timestamp.",
                QualityRuleCategory.COMPLETENESS, QualityRuleSeverity.MEDIUM, "OBSERVATION"),
            rule("OBSERVATION_NON_POSITIVE", "Observation value validity",
                "Flags missing, zero or negative observation values for manual review.",
                QualityRuleCategory.VALIDITY, QualityRuleSeverity.HIGH, "OBSERVATION"),
            rule("POTENTIAL_DUPLICATE_PATIENT", "Potential duplicate patients",
                "Flags patients with matching name and date of birth for human review.",
                QualityRuleCategory.UNIQUENESS, QualityRuleSeverity.MEDIUM, "PATIENT")
        );

        for (QualityRule rule : defaults) {
            if (!repository.existsByRuleCode(rule.getRuleCode())) {
                repository.save(rule);
            }
        }
    }

    private QualityRule rule(
        String code,
        String name,
        String description,
        QualityRuleCategory category,
        QualityRuleSeverity severity,
        String resourceType
    ) {
        return new QualityRule(
            code, name, description, category, severity, resourceType
        );
    }
}
