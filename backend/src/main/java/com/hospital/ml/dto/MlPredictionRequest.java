package com.hospital.ml.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Map;

public record MlPredictionRequest(
        @JsonProperty("features") Map<String, Object> features,
        @JsonProperty("threshold") Double threshold) {
}
