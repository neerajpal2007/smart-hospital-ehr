
package com.hospital.ml.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record ReadmissionPredictionResponse(

        Integer prediction,

        @JsonProperty("prediction_label")
        String predictionLabel,

        @JsonProperty("readmission_probability")
        Double readmissionProbability,

        @JsonProperty("readmission_probability_percent")
        Double readmissionProbabilityPercent,

        Double threshold,

        String model,

        String disclaimer

) {
}
