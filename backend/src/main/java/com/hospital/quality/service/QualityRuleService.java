package com.hospital.quality.service;

import com.hospital.quality.dto.QualityRuleRequest;
import com.hospital.quality.dto.QualityRuleResponse;
import com.hospital.quality.entity.QualityRule;
import com.hospital.quality.repository.QualityRuleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class QualityRuleService {

    private final QualityRuleRepository repository;

    @Transactional
    public QualityRuleResponse create(String ruleCode, QualityRuleRequest request) {
        String normalizedCode = ruleCode == null ? "" : ruleCode.trim().toUpperCase();

        if (normalizedCode.isBlank() || normalizedCode.length() > 100) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "ruleCode must contain between 1 and 100 characters"
            );
        }

        if (repository.existsByRuleCode(normalizedCode)) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Rule code already exists"
            );
        }

        QualityRule rule = new QualityRule(
            normalizedCode,
            request.name().trim(),
            request.description(),
            request.category(),
            request.severity(),
            request.resourceType()
        );
        rule.setEnabled(request.enabled());

        return toResponse(repository.save(rule));
    }

    @Transactional(readOnly = true)
    public List<QualityRuleResponse> getAll() {
        return repository.findAllByOrderByCreatedAtDesc()
            .stream()
            .map(this::toResponse)
            .toList();
    }

    @Transactional(readOnly = true)
    public List<QualityRuleResponse> getEnabled() {
        return repository.findAllByEnabledTrueOrderByRuleCodeAsc()
            .stream()
            .map(this::toResponse)
            .toList();
    }

    @Transactional
    public QualityRuleResponse update(UUID id, QualityRuleRequest request) {
        QualityRule rule = findRule(id);
        rule.update(
            request.name().trim(),
            request.description(),
            request.category(),
            request.severity(),
            request.resourceType(),
            request.enabled()
        );
        return toResponse(rule);
    }

    @Transactional
    public void changeStatus(UUID id, boolean enabled) {
        findRule(id).setEnabled(enabled);
    }

    private QualityRule findRule(UUID id) {
        return repository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Quality rule not found"
            ));
    }

    private QualityRuleResponse toResponse(QualityRule rule) {
        return new QualityRuleResponse(
            rule.getId(),
            rule.getRuleCode(),
            rule.getName(),
            rule.getDescription(),
            rule.getCategory(),
            rule.getSeverity(),
            rule.getResourceType(),
            rule.isEnabled(),
            rule.getCreatedAt(),
            rule.getUpdatedAt()
        );
    }
}
