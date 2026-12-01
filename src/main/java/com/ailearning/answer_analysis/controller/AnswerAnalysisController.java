package com.ailearning.answer_analysis.controller;

import com.ailearning.answer_analysis.dto.request.AnswerAnalysisRequest;
import com.ailearning.answer_analysis.dto.response.AnswerAnalysisResponse;
import com.ailearning.answer_analysis.service.AnswerAnalysisService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping({"/api/answer-analysis", "/api/v1/answer-analysis"})
public class AnswerAnalysisController {

    private final AnswerAnalysisService answerAnalysisService;
    private final int serverPort;
    private final String progressServiceUrl;

    public AnswerAnalysisController(
            AnswerAnalysisService answerAnalysisService,
            @Value("${server.port:8091}") int serverPort,
            @Value("${progress.service.base-url:http://localhost:8088}") String progressServiceUrl) {
        this.answerAnalysisService = answerAnalysisService;
        this.serverPort = serverPort;
        this.progressServiceUrl = progressServiceUrl;
    }

    @PostMapping("/analyze")
    public ResponseEntity<AnswerAnalysisResponse> analyzeAnswers(
            @Valid @RequestBody AnswerAnalysisRequest request) {

        AnswerAnalysisResponse response =
                answerAnalysisService.analyzeAnswers(request);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> health() {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("status", "UP");
        body.put("service", "answer-analysis-service");
        body.put("port", serverPort);
        body.put("progressServiceUrl", progressServiceUrl);
        return ResponseEntity.ok(body);
    }
}
