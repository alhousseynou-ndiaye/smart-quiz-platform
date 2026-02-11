package com.smartquiz.platform.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.smartquiz.platform.domain.enumeration.ReminderKind;
import com.smartquiz.platform.domain.enumeration.ReminderStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.time.Instant;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

/**
 * A ReviewReminder.
 */
@Entity
@Table(name = "review_reminder")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@SuppressWarnings("common-java:DuplicatedBlocks")
public class ReviewReminder implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    @NotNull
    @Column(name = "due_at", nullable = false)
    private Instant dueAt;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private ReminderStatus status;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "kind", nullable = false)
    private ReminderKind kind;

    @NotNull
    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "done_at")
    private Instant doneAt;

    @ManyToOne(fetch = FetchType.LAZY)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(value = { "subject", "type" }, allowSetters = true)
    private Question question;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public ReviewReminder id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Instant getDueAt() {
        return this.dueAt;
    }

    public ReviewReminder dueAt(Instant dueAt) {
        this.setDueAt(dueAt);
        return this;
    }

    public void setDueAt(Instant dueAt) {
        this.dueAt = dueAt;
    }

    public ReminderStatus getStatus() {
        return this.status;
    }

    public ReviewReminder status(ReminderStatus status) {
        this.setStatus(status);
        return this;
    }

    public void setStatus(ReminderStatus status) {
        this.status = status;
    }

    public ReminderKind getKind() {
        return this.kind;
    }

    public ReviewReminder kind(ReminderKind kind) {
        this.setKind(kind);
        return this;
    }

    public void setKind(ReminderKind kind) {
        this.kind = kind;
    }

    public Instant getCreatedAt() {
        return this.createdAt;
    }

    public ReviewReminder createdAt(Instant createdAt) {
        this.setCreatedAt(createdAt);
        return this;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public Instant getDoneAt() {
        return this.doneAt;
    }

    public ReviewReminder doneAt(Instant doneAt) {
        this.setDoneAt(doneAt);
        return this;
    }

    public void setDoneAt(Instant doneAt) {
        this.doneAt = doneAt;
    }

    public User getUser() {
        return this.user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public ReviewReminder user(User user) {
        this.setUser(user);
        return this;
    }

    public Question getQuestion() {
        return this.question;
    }

    public void setQuestion(Question question) {
        this.question = question;
    }

    public ReviewReminder question(Question question) {
        this.setQuestion(question);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ReviewReminder)) {
            return false;
        }
        return getId() != null && getId().equals(((ReviewReminder) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "ReviewReminder{" +
            "id=" + getId() +
            ", dueAt='" + getDueAt() + "'" +
            ", status='" + getStatus() + "'" +
            ", kind='" + getKind() + "'" +
            ", createdAt='" + getCreatedAt() + "'" +
            ", doneAt='" + getDoneAt() + "'" +
            "}";
    }
}
