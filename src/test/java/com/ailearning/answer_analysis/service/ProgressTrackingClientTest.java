package com.ailearning.answer_analysis.service;

import com.ailearning.answer_analysis.dto.request.AnswerAnalysisRequest;
import com.ailearning.answer_analysis.dto.response.AnswerAnalysisResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

import java.io.IOException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.client.ExpectedCount.once;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.jsonPath;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class ProgressTrackingClientTest {

    private MockRestServiceServer server;
    private ProgressTrackingClient client;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder().baseUrl("http://localhost:8088");
        server = MockRestServiceServer.bindTo(builder).build();
        client = new ProgressTrackingClient(builder, "http://localhost:8088", true);
    }

    private AnswerAnalysisResponse sampleResponse(double scorePct, int pendingCount, double evalMarks) {
        AnswerAnalysisResponse resp = new AnswerAnalysisResponse();
        resp.setStudentId(42L);
        resp.setActivityId(101L);
        resp.setAttemptId(555L);
        resp.setCorrectAnswers(4);
        resp.setScorePercentage(scorePct);
        resp.setPendingEvaluationQuestions(pendingCount);
        resp.setEvaluatedPossibleMarks(evalMarks);
        return resp;
    }

    @Test
    void syncsMapActivityCompletionToLevelCompleteEndpoint() {
        server.expect(once(), requestTo("http://localhost:8088/api/v1/progress/activity-map/level-complete"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(jsonPath("$.userId").value(42))
                .andExpect(jsonPath("$.courseId").value(3))
                .andExpect(jsonPath("$.moduleId").value(9))
                .andExpect(jsonPath("$.levelNumber").value(2))
                .andExpect(jsonPath("$.totalLevels").value(2))
                .andExpect(jsonPath("$.isBossLevel").value(true))
                .andExpect(jsonPath("$.subjectName").value("Mathematics"))
                .andExpect(jsonPath("$.scorePercentage").value(85.5))
                .andRespond(withSuccess("{\"success\":true}", MediaType.APPLICATION_JSON));

        AnswerAnalysisRequest req = new AnswerAnalysisRequest();
        req.setStudentId(42L);
        req.setActivityId(101L);
        req.setAttemptId(555L);
        req.setCourseId(3L);
        req.setModuleId(9L);
        req.setLevelNumber(2);
        req.setTotalLevels(2);
        req.setSubjectName("Mathematics");
        req.setTimeSpentMins(4);
        req.setSyncProgress(true);
        req.setQuestions(List.of());

        ProgressTrackingClient.ProgressSyncOutcome outcome =
                client.syncAnalysisResult(req, sampleResponse(85.5, 0, 10.0));

        assertTrue(outcome.synced());
        assertEquals("SYNCED", outcome.status());
        server.verify();
    }

    @Test
    void syncsPracticeCompletionToRecordEndpointAndDegradesWhenOffline() {
        server.expect(once(), requestTo("http://localhost:8088/api/v1/progress/record"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(jsonPath("$.userId").value(42))
                .andExpect(jsonPath("$.activityId").value(777))
                .andExpect(jsonPath("$.subjectName").value("ICT"))
                .andExpect(jsonPath("$.starsEarned").value(20))
                .andRespond(withSuccess("{\"success\":true}", MediaType.APPLICATION_JSON));

        AnswerAnalysisRequest req = new AnswerAnalysisRequest();
        req.setStudentId(42L);
        req.setActivityId(777L);
        req.setAttemptId(556L);
        req.setSource("AI_PRACTICE");
        req.setSubjectName("ICT");
        req.setSyncProgress(true);
        req.setQuestions(List.of());

        ProgressTrackingClient.ProgressSyncOutcome outcome =
                client.syncAnalysisResult(req, sampleResponse(80.0, 0, 10.0));

        assertTrue(outcome.synced());
        assertEquals("SYNCED", outcome.status());
        server.verify();

        server.reset();
        server.expect(once(), requestTo("http://localhost:8088/api/v1/progress/record"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(request -> {
                    throw new ResourceAccessException("Connection refused", new IOException("refused"));
                });

        ProgressTrackingClient.ProgressSyncOutcome offline =
                client.syncAnalysisResult(req, sampleResponse(80.0, 0, 10.0));

        assertFalse(offline.synced());
        assertEquals("UNAVAILABLE", offline.status());
        server.verify();
    }

    @Test
    void skipsSyncWhenDisabledOrPendingEvaluation() {
        AnswerAnalysisRequest skippedReq = new AnswerAnalysisRequest();
        skippedReq.setStudentId(42L);
        skippedReq.setCourseId(1L);
        skippedReq.setModuleId(2L);
        skippedReq.setSyncProgress(false);

        ProgressTrackingClient.ProgressSyncOutcome skipped =
                client.syncAnalysisResult(skippedReq, sampleResponse(100.0, 0, 5.0));
        assertFalse(skipped.synced());
        assertEquals("SKIPPED", skipped.status());

        skippedReq.setSyncProgress(true);
        ProgressTrackingClient.ProgressSyncOutcome pending =
                client.syncAnalysisResult(skippedReq, sampleResponse(0.0, 2, 0.0));
        assertFalse(pending.synced());
        assertEquals("PENDING_EVALUATION", pending.status());

        server.verify();
    }
}
