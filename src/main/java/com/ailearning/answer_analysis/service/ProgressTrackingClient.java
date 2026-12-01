package com.ailearning.answer_analysis.service;

import com.ailearning.answer_analysis.dto.request.AnswerAnalysisRequest;
import com.ailearning.answer_analysis.dto.response.AnswerAnalysisResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Publishes evaluated activity results downstream to Progress Tracking Service
 * (Architecture Diagram: Answer Analysis API -> Progress Tracking Service).
 */
@Slf4j
@Service
public class ProgressTrackingClient {

    private final RestClient restClient;
    private final String baseUrl;
    private final boolean enabled;

    public ProgressTrackingClient(
            @Qualifier("progressRestClientBuilder") RestClient.Builder restClientBuilder,
            @Value("${progress.service.base-url:http://localhost:8088}") String baseUrl,
            @Value("${progress.sync.enabled:true}") boolean enabled
    ) {
        this.baseUrl = (baseUrl == null || baseUrl.isBlank())
                ? "http://localhost:8088"
                : baseUrl.replaceAll("/+$", "");
        this.restClient = restClientBuilder.baseUrl(this.baseUrl).build();
        this.enabled = enabled;
    }

    public ProgressSyncOutcome syncAnalysisResult(
            AnswerAnalysisRequest request,
            AnswerAnalysisResponse response
    ) {
        if (!enabled || request == null || response == null || request.getStudentId() == null) {
            return new ProgressSyncOutcome(false, "SKIPPED");
        }

        boolean shouldSync = Boolean.TRUE.equals(request.getSyncProgress())
                || (request.getSyncProgress() == null
                && request.getCourseId() != null
                && request.getModuleId() != null);
        if (!shouldSync) {
            return new ProgressSyncOutcome(false, "SKIPPED");
        }

        if (response.getPendingEvaluationQuestions() > 0 && response.getEvaluatedPossibleMarks() <= 0) {
            return new ProgressSyncOutcome(false, "PENDING_EVALUATION");
        }

        boolean isMapCompletion = request.getCourseId() != null
                && request.getModuleId() != null
                && !"AI_PRACTICE".equalsIgnoreCase(request.getSource());

        String endpointPath = isMapCompletion
                ? "/api/v1/progress/activity-map/level-complete"
                : "/api/v1/progress/record";
        Map<String, Object> payload = isMapCompletion
                ? buildMapLevelPayload(request, response)
                : buildPracticePayload(request, response);

        try {
            ResponseEntity<Void> httpResponse = restClient.post()
                    .uri(endpointPath)
                    .contentType(MediaType.APPLICATION_JSON)
                    .accept(MediaType.APPLICATION_JSON)
                    .body(payload)
                    .retrieve()
                    .toBodilessEntity();

            if (httpResponse.getStatusCode().is2xxSuccessful()) {
                log.info("Synced analyzed attemptId={} for studentId={} to {}{}",
                        request.getAttemptId(), request.getStudentId(), baseUrl, endpointPath);
                return new ProgressSyncOutcome(true, "SYNCED");
            }
            return new ProgressSyncOutcome(false, "UNAVAILABLE");
        } catch (RestClientException ex) {
            log.warn("Progress Tracking sync failed for studentId={} at {}{}: {}",
                    request.getStudentId(), baseUrl, endpointPath, ex.getMessage());
            return new ProgressSyncOutcome(false, "UNAVAILABLE");
        }
    }

    private Map<String, Object> buildMapLevelPayload(
            AnswerAnalysisRequest request,
            AnswerAnalysisResponse response
    ) {
        int totalLevels = positiveOrDefault(request.getTotalLevels(), 1);
        int levelNum = positiveOrDefault(request.getLevelNumber(), 1);
        boolean isBossLevel = levelNum >= totalLevels;

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("userId", request.getStudentId());
        body.put("courseId", request.getCourseId());
        body.put("moduleId", request.getModuleId());
        body.put("levelNumber", levelNum);
        body.put("isBossLevel", isBossLevel);
        body.put("totalLevels", totalLevels);
        if (request.getTotalModules() != null && request.getTotalModules() > 0) {
            body.put("totalModules", request.getTotalModules());
        }
        if (request.getTotalCourses() != null && request.getTotalCourses() > 0) {
            body.put("totalCourses", request.getTotalCourses());
        }
        body.put("subjectName", resolveSubject(request.getSubjectName()));
        body.put("scorePercentage", BigDecimal.valueOf(response.getScorePercentage()).setScale(2, RoundingMode.HALF_UP));
        body.put("timeSpentMins", positiveOrDefault(request.getTimeSpentMins(), 1));
        return body;
    }

    private Map<String, Object> buildPracticePayload(
            AnswerAnalysisRequest request,
            AnswerAnalysisResponse response
    ) {
        int defaultStars = response.getCorrectAnswers() > 0 ? response.getCorrectAnswers() * 5 : 0;
        int stars = request.getStarsEarned() != null ? Math.max(0, request.getStarsEarned()) : defaultStars;

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("userId", request.getStudentId());
        body.put("activityId", request.getActivityId());
        body.put("subjectName", resolveSubject(request.getSubjectName()));
        body.put("scorePercentage", BigDecimal.valueOf(response.getScorePercentage()).setScale(2, RoundingMode.HALF_UP));
        body.put("starsEarned", stars);
        body.put("timeSpentMins", positiveOrDefault(request.getTimeSpentMins(), 1));
        return body;
    }

    private int positiveOrDefault(Integer value, int fallback) {
        return (value != null && value > 0) ? value : fallback;
    }

    private String resolveSubject(String subjectName) {
        return (subjectName != null && !subjectName.isBlank()) ? subjectName.trim() : "General";
    }

    public record ProgressSyncOutcome(boolean synced, String status) {
    }
}
