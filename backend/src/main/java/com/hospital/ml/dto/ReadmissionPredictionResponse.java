package com.hospital.ml.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record ReadmissionPredictionResponse(
        @JsonProperty("prediction") Integer prediction,
        @JsonProperty("prediction_label") String predictionLabel,
        @JsonProperty("readmission_probability") Double readmissionProbability,
        @JsonProperty("readmission_probability_percent") Double readmissionProbabilityPercent,
        @JsonProperty("threshold") Double threshold,
        @JsonProperty("model") String model,
        @JsonProperty("disclaimer") String disclaimer) {
}
