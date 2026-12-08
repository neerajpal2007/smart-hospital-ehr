package com.hospital.ml.service;

import com.hospital.ml.client.MlPredictionClient;
import com.hospital.ml.dto.MlPredictionRequest;
import com.hospital.ml.dto.ReadmissionPredictionResponse;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;

@Service
public class MlPredictionService {

    private final MlPredictionClient mlPredictionClient;

    public MlPredictionService(MlPredictionClient mlPredictionClient) {
        this.mlPredictionClient = mlPredictionClient;
    }

    public ReadmissionPredictionResponse predict(MlPredictionRequest request) {
        try {
            return mlPredictionClient.predict(request);
        } catch (RestClientException exception) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "The ML prediction service is currently unavailable",
                    exception);
        }
    }
}
