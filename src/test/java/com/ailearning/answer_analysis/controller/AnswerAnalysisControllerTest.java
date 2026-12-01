package com.ailearning.answer_analysis.controller;

import com.ailearning.answer_analysis.config.CorsConfig;
import com.ailearning.answer_analysis.dto.request.AnswerAnalysisRequest;
import com.ailearning.answer_analysis.dto.request.QuestionAnswerRequest;
import com.ailearning.answer_analysis.dto.response.AnswerAnalysisResponse;
import com.ailearning.answer_analysis.service.AnswerAnalysisService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = {AnswerAnalysisController.class, HealthController.class})
@Import(CorsConfig.class)
class AnswerAnalysisControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private AnswerAnalysisService answerAnalysisService;

    @Test
    void healthEndpointsExposePort8091AndStatusUp() throws Exception {
        mockMvc.perform(get("/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"))
                .andExpect(jsonPath("$.service").value("answer-analysis-service"))
                .andExpect(jsonPath("$.port").value(8091));

        mockMvc.perform(get("/api/answer-analysis/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));

        mockMvc.perform(get("/api/v1/answer-analysis/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
    }

    @Test
    void supportsLegacyAndVersionedAnalyzeEndpointsWithValidation() throws Exception {
        AnswerAnalysisResponse mockResp = new AnswerAnalysisResponse();
        mockResp.setActivityId(10L);
        mockResp.setAttemptId(99L);
        mockResp.setStudentId(42L);
        mockResp.setTotalQuestions(1);
        mockResp.setCorrectAnswers(1);
        mockResp.setScorePercentage(100.0);
        mockResp.setProgressSynced(true);
        mockResp.setProgressSyncStatus("SYNCED");

        when(answerAnalysisService.analyzeAnswers(any(AnswerAnalysisRequest.class)))
                .thenReturn(mockResp);

        QuestionAnswerRequest q = new QuestionAnswerRequest();
        q.setQuestionNumber(1);
        q.setQuestionType("MCQ");
        q.setMaxMarks(2.0);
        q.setStudentAnswer("4");
        q.setCorrectAnswer("4");

        AnswerAnalysisRequest req = new AnswerAnalysisRequest();
        req.setActivityId(10L);
        req.setAttemptId(99L);
        req.setStudentId(42L);
        req.setQuestions(List.of(q));

        String json = objectMapper.writeValueAsString(req);

        mockMvc.perform(post("/api/answer-analysis/analyze")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.scorePercentage").value(100.0))
                .andExpect(jsonPath("$.progressSynced").value(true))
                .andExpect(jsonPath("$.progressSyncStatus").value("SYNCED"));

        mockMvc.perform(post("/api/v1/answer-analysis/analyze")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.correctAnswers").value(1));

        mockMvc.perform(post("/api/answer-analysis/analyze")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.errors.questions").exists());
    }

    @Test
    void allowsCorsPreflightFromStudentUi() throws Exception {
        mockMvc.perform(options("/api/answer-analysis/analyze")
                        .header(HttpHeaders.ORIGIN, "http://localhost:3001")
                        .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "POST")
                        .header(HttpHeaders.ACCESS_CONTROL_REQUEST_HEADERS, "Authorization, Content-Type"))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, "http://localhost:3001"))
                .andExpect(header().string(HttpHeaders.ACCESS_CONTROL_ALLOW_METHODS, containsString("POST")));
    }
}
