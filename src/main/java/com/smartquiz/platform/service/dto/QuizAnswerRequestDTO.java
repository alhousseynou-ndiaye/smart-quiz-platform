package com.smartquiz.platform.service.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public class QuizAnswerRequestDTO {

    @NotNull
    private Long subjectId;

    @NotNull
    private Long questionId;

    @NotNull
    private Boolean isCorrect;

    @Min(0)
    private Long timeSpentMs;

    @NotNull
    @Min(0)
    @Max(2)
    private Integer selfReportedRecall;

    @Pattern(regexp = "^[ABCD]$")
    private String selectedChoice;

    private String freeTextAnswer;

    public Long getSubjectId() {
        return subjectId;
    }

    public void setSubjectId(Long subjectId) {
        this.subjectId = subjectId;
    }

    public Long getQuestionId() {
        return questionId;
    }

    public void setQuestionId(Long questionId) {
        this.questionId = questionId;
    }

    public Boolean getIsCorrect() {
        return isCorrect;
    }

    public void setIsCorrect(Boolean isCorrect) {
        this.isCorrect = isCorrect;
    }

    public Long getTimeSpentMs() {
        return timeSpentMs;
    }

    public void setTimeSpentMs(Long timeSpentMs) {
        this.timeSpentMs = timeSpentMs;
    }

    public Integer getSelfReportedRecall() {
        return selfReportedRecall;
    }

    public void setSelfReportedRecall(Integer selfReportedRecall) {
        this.selfReportedRecall = selfReportedRecall;
    }

    public String getSelectedChoice() {
        return selectedChoice;
    }

    public void setSelectedChoice(String selectedChoice) {
        this.selectedChoice = selectedChoice;
    }

    public String getFreeTextAnswer() {
        return freeTextAnswer;
    }

    public void setFreeTextAnswer(String freeTextAnswer) {
        this.freeTextAnswer = freeTextAnswer;
    }
}
