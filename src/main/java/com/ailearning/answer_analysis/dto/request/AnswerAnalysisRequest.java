package com.ailearning.answer_analysis.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.List;

public class AnswerAnalysisRequest {

    @NotNull(message = "Activity ID is required")
    @Positive(message = "Activity ID must be positive")
    private Long activityId;

    @NotNull(message = "Attempt ID is required")
    @Positive(message = "Attempt ID must be positive")
    private Long attemptId;

    @NotNull(message = "Student ID is required")
    @Positive(message = "Student ID must be positive")
    private Long studentId;

    // Overall activity format: QUIZ, TIMED_QUIZ, POLL, etc.
    private String activityType;

    @NotEmpty(message = "Questions are required for analysis")
    @Valid
    private List<QuestionAnswerRequest> questions;

    // Optional context used to forward verified scores to Progress Tracking Service
    private String source;
    private String subjectName;
    private Long courseId;
    private Long moduleId;
    private Integer levelNumber;
    private Integer totalLevels;
    private Integer totalModules;
    private Integer totalCourses;
    private Integer timeSpentMins;
    private Integer starsEarned;
    private Boolean syncProgress;

    public AnswerAnalysisRequest() {
    }

    public Long getActivityId() {
        return activityId;
    }

    public void setActivityId(Long activityId) {
        this.activityId = activityId;
    }

    public Long getAttemptId() {
        return attemptId;
    }

    public void setAttemptId(Long attemptId) {
        this.attemptId = attemptId;
    }

    public Long getStudentId() {
        return studentId;
    }

    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }

    public String getActivityType() {
        return activityType;
    }

    public void setActivityType(String activityType) {
        this.activityType = activityType;
    }

    public List<QuestionAnswerRequest> getQuestions() {
        return questions;
    }

    public void setQuestions(List<QuestionAnswerRequest> questions) {
        this.questions = questions;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }

    public String getSubjectName() {
        return subjectName;
    }

    public void setSubjectName(String subjectName) {
        this.subjectName = subjectName;
    }

    public Long getCourseId() {
        return courseId;
    }

    public void setCourseId(Long courseId) {
        this.courseId = courseId;
    }

    public Long getModuleId() {
        return moduleId;
    }

    public void setModuleId(Long moduleId) {
        this.moduleId = moduleId;
    }

    public Integer getLevelNumber() {
        return levelNumber;
    }

    public void setLevelNumber(Integer levelNumber) {
        this.levelNumber = levelNumber;
    }

    public Integer getTotalLevels() {
        return totalLevels;
    }

    public void setTotalLevels(Integer totalLevels) {
        this.totalLevels = totalLevels;
    }

    public Integer getTotalModules() {
        return totalModules;
    }

    public void setTotalModules(Integer totalModules) {
        this.totalModules = totalModules;
    }

    public Integer getTotalCourses() {
        return totalCourses;
    }

    public void setTotalCourses(Integer totalCourses) {
        this.totalCourses = totalCourses;
    }

    public Integer getTimeSpentMins() {
        return timeSpentMins;
    }

    public void setTimeSpentMins(Integer timeSpentMins) {
        this.timeSpentMins = timeSpentMins;
    }

    public Integer getStarsEarned() {
        return starsEarned;
    }

    public void setStarsEarned(Integer starsEarned) {
        this.starsEarned = starsEarned;
    }

    public Boolean getSyncProgress() {
        return syncProgress;
    }

    public void setSyncProgress(Boolean syncProgress) {
        this.syncProgress = syncProgress;
    }
}
