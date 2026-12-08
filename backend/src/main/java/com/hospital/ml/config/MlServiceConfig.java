package com.hospital.ml.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class MlServiceConfig {

    @Bean
    public RestClient mlRestClient(
            RestClient.Builder builder,
            @Value("${app.ml.base-url}") String mlServiceBaseUrl) {
        return builder
                .baseUrl(mlServiceBaseUrl)
                .build();
    }
}
