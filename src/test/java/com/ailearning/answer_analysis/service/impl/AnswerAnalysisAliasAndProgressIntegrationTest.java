package com.ailearning.answer_analysis.service.impl;

import com.ailearning.answer_analysis.dto.request.AnswerAnalysisRequest;
import com.ailearning.answer_analysis.dto.request.QuestionAnswerRequest;
import com.ailearning.answer_analysis.dto.response.AnswerAnalysisResponse;
import com.ailearning.answer_analysis.service.ProgressTrackingClient;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AnswerAnalysisAliasAndProgressIntegrationTest {

    @Test
    void evaluatesStudentUiQuestionAliasesAndRecordsProgressSyncStatus() {
        ProgressTrackingClient mockClient = Mockito.mock(ProgressTrackingClient.class);
        when(mockClient.syncAnalysisResult(any(), any()))
                .thenReturn(new ProgressTrackingClient.ProgressSyncOutcome(true, "SYNCED"));

        AnswerAnalysisServiceImpl service = new AnswerAnalysisServiceImpl(mockClient);

        QuestionAnswerRequest timedQuiz = new QuestionAnswerRequest();
        timedQuiz.setQuestionNumber(1);
        timedQuiz.setQuestionType("TIMED_QUIZ");
        timedQuiz.setMaxMarks(2.0);
        timedQuiz.setStudentAnswer("Jupiter");
        timedQuiz.setCorrectAnswer("jupiter");

        QuestionAnswerRequest fillBlank = new QuestionAnswerRequest();
        fillBlank.setQuestionNumber(2);
        fillBlank.setQuestionType("FILL_BLANKS");
        fillBlank.setMaxMarks(2.0);
        fillBlank.setStudentAnswer("Photosynthesis");
        fillBlank.setCorrectAnswer("photosynthesis");

        QuestionAnswerRequest matching = new QuestionAnswerRequest();
        matching.setQuestionNumber(3);
        matching.setQuestionType("MATCH_FOLLOWING");
        matching.setMaxMarks(2.0);
        matching.setStudentMatchingAnswers(Map.of("1", "A"));
        matching.setCorrectMatchingAnswers(Map.of("1", "A"));

        AnswerAnalysisRequest req = new AnswerAnalysisRequest();
        req.setActivityId(15L);
        req.setAttemptId(300L);
        req.setStudentId(42L);
        req.setCourseId(2L);
        req.setModuleId(8L);
        req.setSubjectName("Environmental Studies");
        req.setSyncProgress(true);
        req.setQuestions(List.of(timedQuiz, fillBlank, matching));

        AnswerAnalysisResponse response = service.analyzeAnswers(req);

        assertEquals(3, response.getCorrectAnswers());
        assertEquals(100.0, response.getScorePercentage());
        assertTrue(response.isProgressSynced());
        assertEquals("SYNCED", response.getProgressSyncStatus());
        verify(mockClient).syncAnalysisResult(req, response);
    }
}
