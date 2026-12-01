package com.ailearning.answer_analysis.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
public class HealthController {

    @Value("${server.port:8091}")
    private int serverPort;

    @Value("${progress.service.base-url:http://localhost:8088}")
    private String progressServiceUrl;

    @GetMapping({"/", "/health"})
    public ResponseEntity<Map<String, Object>> health() {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("status", "UP");
        body.put("service", "answer-analysis-service");
        body.put("port", serverPort);
        body.put("progressServiceUrl", progressServiceUrl);
        return ResponseEntity.ok(body);
    }
}
