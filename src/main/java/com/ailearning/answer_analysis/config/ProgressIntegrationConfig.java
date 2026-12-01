package com.ailearning.answer_analysis.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import java.time.Duration;

@Configuration
public class ProgressIntegrationConfig {

    @Bean("progressRestClientBuilder")
    public RestClient.Builder progressRestClientBuilder(
            @Value("${progress.service.base-url:http://localhost:8088}") String progressServiceUrl,
            @Value("${progress.sync.connect-timeout-ms:1500}") int connectTimeoutMs,
            @Value("${progress.sync.read-timeout-ms:3000}") int readTimeoutMs
    ) {
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(Duration.ofMillis(Math.max(500, connectTimeoutMs)));
        requestFactory.setReadTimeout(Duration.ofMillis(Math.max(1000, readTimeoutMs)));

        String baseUrl = (progressServiceUrl == null || progressServiceUrl.isBlank())
                ? "http://localhost:8088"
                : progressServiceUrl.replaceAll("/+$", "");

        return RestClient.builder()
                .baseUrl(baseUrl)
                .requestFactory(requestFactory);
    }
}
