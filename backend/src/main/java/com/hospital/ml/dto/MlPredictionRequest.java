
package com.hospital.ml.dto;

import java.util.Map;

public record MlPredictionRequest(
        Map<String, Object> features,
        Double threshold
) {
}
