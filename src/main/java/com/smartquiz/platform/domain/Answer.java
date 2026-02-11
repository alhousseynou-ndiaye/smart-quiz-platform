package com.smartquiz.platform.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import java.io.Serializable;
import java.time.Instant;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

/**
 * A Answer.
 */
@Entity
@Table(name = "answer")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@SuppressWarnings("common-java:DuplicatedBlocks")
public class Answer implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    @NotNull
    @Column(name = "answered_at", nullable = false)
    private Instant answeredAt;

    @NotNull
    @Column(name = "is_correct", nullable = false)
    private Boolean isCorrect;

    @Min(value = 0L)
    @Column(name = "time_spent_ms")
    private Long timeSpentMs;

    @NotNull
    @Min(value = 0)
    @Max(value = 2)
    @Column(name = "self_reported_recall", nullable = false)
    private Integer selfReportedRecall;

    @NotNull
    @Min(value = 1)
    @Max(value = 5)
    @Column(name = "difficulty_at_answer", nullable = false)
    private Integer difficultyAtAnswer;

    @Pattern(regexp = "^[ABCD]$")
    @Column(name = "selected_choice")
    private String selectedChoice;

    @Lob
    @JdbcTypeCode(SqlTypes.LONGVARCHAR)
    @Column(name = "free_text_answer")
    private String freeTextAnswer;

    @ManyToOne(fetch = FetchType.LAZY)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(value = { "subject", "type" }, allowSetters = true)
    private Question question;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public Answer id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Instant getAnsweredAt() {
        return this.answeredAt;
    }

    public Answer answeredAt(Instant answeredAt) {
        this.setAnsweredAt(answeredAt);
        return this;
    }

    public void setAnsweredAt(Instant answeredAt) {
        this.answeredAt = answeredAt;
    }

    public Boolean getIsCorrect() {
        return this.isCorrect;
    }

    public Answer isCorrect(Boolean isCorrect) {
        this.setIsCorrect(isCorrect);
        return this;
    }

    public void setIsCorrect(Boolean isCorrect) {
        this.isCorrect = isCorrect;
    }

    public Long getTimeSpentMs() {
        return this.timeSpentMs;
    }

    public Answer timeSpentMs(Long timeSpentMs) {
        this.setTimeSpentMs(timeSpentMs);
        return this;
    }

    public void setTimeSpentMs(Long timeSpentMs) {
        this.timeSpentMs = timeSpentMs;
    }

    public Integer getSelfReportedRecall() {
        return this.selfReportedRecall;
    }

    public Answer selfReportedRecall(Integer selfReportedRecall) {
        this.setSelfReportedRecall(selfReportedRecall);
        return this;
    }

    public void setSelfReportedRecall(Integer selfReportedRecall) {
        this.selfReportedRecall = selfReportedRecall;
    }

    public Integer getDifficultyAtAnswer() {
        return this.difficultyAtAnswer;
    }

    public Answer difficultyAtAnswer(Integer difficultyAtAnswer) {
        this.setDifficultyAtAnswer(difficultyAtAnswer);
        return this;
    }

    public void setDifficultyAtAnswer(Integer difficultyAtAnswer) {
        this.difficultyAtAnswer = difficultyAtAnswer;
    }

    public String getSelectedChoice() {
        return this.selectedChoice;
    }

    public Answer selectedChoice(String selectedChoice) {
        this.setSelectedChoice(selectedChoice);
        return this;
    }

    public void setSelectedChoice(String selectedChoice) {
        this.selectedChoice = selectedChoice;
    }

    public String getFreeTextAnswer() {
        return this.freeTextAnswer;
    }

    public Answer freeTextAnswer(String freeTextAnswer) {
        this.setFreeTextAnswer(freeTextAnswer);
        return this;
    }

    public void setFreeTextAnswer(String freeTextAnswer) {
        this.freeTextAnswer = freeTextAnswer;
    }

    public User getUser() {
        return this.user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public Answer user(User user) {
        this.setUser(user);
        return this;
    }

    public Question getQuestion() {
        return this.question;
    }

    public void setQuestion(Question question) {
        this.question = question;
    }

    public Answer question(Question question) {
        this.setQuestion(question);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Answer)) {
            return false;
        }
        return getId() != null && getId().equals(((Answer) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "Answer{" +
            "id=" + getId() +
            ", answeredAt='" + getAnsweredAt() + "'" +
            ", isCorrect='" + getIsCorrect() + "'" +
            ", timeSpentMs=" + getTimeSpentMs() +
            ", selfReportedRecall=" + getSelfReportedRecall() +
            ", difficultyAtAnswer=" + getDifficultyAtAnswer() +
            ", selectedChoice='" + getSelectedChoice() + "'" +
            ", freeTextAnswer='" + getFreeTextAnswer() + "'" +
            "}";
    }
}
