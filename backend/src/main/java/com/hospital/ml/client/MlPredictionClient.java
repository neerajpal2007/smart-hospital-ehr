package com.hospital.ml.client;

import com.hospital.ml.dto.MlPredictionRequest;
import com.hospital.ml.dto.ReadmissionPredictionResponse;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class MlPredictionClient {

    private final RestClient mlRestClient;

    public MlPredictionClient(RestClient mlRestClient) {
        this.mlRestClient = mlRestClient;
    }

    public ReadmissionPredictionResponse predict(MlPredictionRequest request) {
        if (request == null || request.features() == null || request.features().isEmpty()) {
            throw new IllegalArgumentException("Prediction features must not be empty");
        }

        if (request.threshold() == null
                || request.threshold() < 0.0
                || request.threshold() > 1.0) {
            throw new IllegalArgumentException("Prediction threshold must be between 0 and 1");
        }

        ReadmissionPredictionResponse response = mlRestClient.post()
                .uri("/predict")
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .body(request)
                .retrieve()
                .body(ReadmissionPredictionResponse.class);

        if (response == null) {
            throw new IllegalStateException("ML service returned an empty prediction response");
        }

        return response;
    }
}
