package com.hospital.ml.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.Map;

public record MlPredictionRequest(
        @NotEmpty(message = "Prediction features must not be empty")
        @JsonProperty("features")
        Map<String, Object> features,

        @NotNull(message = "Prediction threshold is required")
        @DecimalMin(value = "0.0", message = "Prediction threshold must be at least 0")
        @DecimalMax(value = "1.0", message = "Prediction threshold must not exceed 1")
        @JsonProperty("threshold")
        Double threshold) {
}
