
package com.hospital.ml.client;

import com.hospital.ml.dto.MlPredictionRequest;
import com.hospital.ml.dto.ReadmissionPredictionResponse;

import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class MlPredictionClient {

    private final RestClient mlRestClient;

    public MlPredictionClient(RestClient mlRestClient) {
        this.mlRestClient = mlRestClient;
    }

    public ReadmissionPredictionResponse predict(
            MlPredictionRequest request) {

        return mlRestClient.post()
                .uri("/predict")
                .body(request)
                .retrieve()
                .body(ReadmissionPredictionResponse.class);
    }
}
