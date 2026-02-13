package com.smartquiz.platform.service;

import com.smartquiz.platform.domain.Answer;
import com.smartquiz.platform.domain.Question;
import com.smartquiz.platform.domain.ReviewReminder;
import com.smartquiz.platform.domain.Subject;
import com.smartquiz.platform.domain.User;
import com.smartquiz.platform.domain.UserStats;
import com.smartquiz.platform.domain.enumeration.ReminderKind;
import com.smartquiz.platform.domain.enumeration.ReminderStatus;
import com.smartquiz.platform.repository.AnswerRepository;
import com.smartquiz.platform.repository.QuestionRepository;
import com.smartquiz.platform.repository.ReviewReminderRepository;
import com.smartquiz.platform.repository.UserStatsRepository;
import com.smartquiz.platform.service.dto.QuizAnswerRequestDTO;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class QuizService {

    private final QuestionRepository questionRepository;
    private final ReviewReminderRepository reminderRepository;
    private final UserStatsRepository userStatsRepository;
    private final AnswerRepository answerRepository;

    public QuizService(
        QuestionRepository questionRepository,
        ReviewReminderRepository reminderRepository,
        UserStatsRepository userStatsRepository,
        AnswerRepository answerRepository
    ) {
        this.questionRepository = questionRepository;
        this.reminderRepository = reminderRepository;
        this.userStatsRepository = userStatsRepository;
        this.answerRepository = answerRepository;
    }

    @Transactional(readOnly = true)
    public java.util.Optional<Question> getNextQuestion(User user, Long subjectId) {
        var now = Instant.now();

        var due = reminderRepository.findFirstByUserIdAndStatusAndDueAtLessThanEqualOrderByDueAtAsc(
            user.getId(),
            ReminderStatus.PENDING,
            now
        );

        if (due.isPresent()) return java.util.Optional.of(due.get().getQuestion());

        var stats = userStatsRepository.findByUserIdAndSubjectId(user.getId(), subjectId);
        int difficulty = stats.map(UserStats::getCurrentDifficulty).orElse(1);

        // version simple: on prend une question de difficulté exacte
        return questionRepository.findFirstBySubjectIdAndDifficultyAndActiveTrue(subjectId, difficulty);
    }

    public void submitAnswer(User user, QuizAnswerRequestDTO req) {
        Instant now = Instant.now();

        Question question = questionRepository
            .findByIdAndActiveTrue(req.getQuestionId())
            .orElseThrow(() -> new IllegalArgumentException("Question not found or inactive"));

        // 1) Charger ou créer UserStats (user + subject)
        UserStats stats = userStatsRepository
            .findByUserIdAndSubjectId(user.getId(), req.getSubjectId())
            .orElseGet(() -> {
                UserStats s = new UserStats();
                s.setUser(user);
                // IMPORTANT: Subject proxy via id (évite un select)
                Subject subject = new Subject();
                subject.setId(req.getSubjectId());
                s.setSubject(subject);

                s.setCurrentDifficulty(1);
                s.setTotalAnswered(0);
                s.setTotalCorrect(0);
                s.setStreakDays(0);
                s.setLastActiveAt(now);
                return s;
            });

        int difficultyAtAnswer = java.util.Optional.ofNullable(stats.getCurrentDifficulty()).orElse(1);

        Answer answer = new Answer();
        answer.setUser(user);
        answer.setQuestion(question);
        answer.setAnsweredAt(now);
        answer.setIsCorrect(req.getIsCorrect());
        answer.setTimeSpentMs(req.getTimeSpentMs());
        answer.setSelfReportedRecall(req.getSelfReportedRecall());
        answer.setDifficultyAtAnswer(difficultyAtAnswer);
        answer.setSelectedChoice(req.getSelectedChoice());
        answer.setFreeTextAnswer(req.getFreeTextAnswer());
        answerRepository.save(answer);

        // Mettre à jour stats
        stats.setTotalAnswered(stats.getTotalAnswered() + 1);
        if (Boolean.TRUE.equals(req.getIsCorrect())) {
            stats.setTotalCorrect(stats.getTotalCorrect() + 1);
        }
        stats.setLastActiveAt(now);

        // Adapter la difficulté (règle simple et stable)
        int newDifficulty = difficultyAtAnswer;
        if (Boolean.TRUE.equals(req.getIsCorrect()) && req.getSelfReportedRecall() >= 1) {
            newDifficulty = Math.min(5, difficultyAtAnswer + 1);
        } else if (!Boolean.TRUE.equals(req.getIsCorrect()) || req.getSelfReportedRecall() == 0) {
            newDifficulty = Math.max(1, difficultyAtAnswer - 1);
        }
        stats.setCurrentDifficulty(newDifficulty);

        userStatsRepository.save(stats);

        //  Reminders : skip anciens PENDING pour cette question + user
        List<ReviewReminder> pending = reminderRepository.findAllByUserIdAndQuestionIdAndStatus(
            user.getId(),
            question.getId(),
            ReminderStatus.PENDING
        );
        for (ReviewReminder r : pending) {
            r.setStatus(ReminderStatus.SKIPPED);
            r.setDoneAt(now);
        }
        reminderRepository.saveAll(pending);

        reminderRepository.save(newReminder(user, question, now.plus(7, ChronoUnit.DAYS), ReminderKind.WEEK_1, now));
        reminderRepository.save(newReminder(user, question, now.plus(21, ChronoUnit.DAYS), ReminderKind.WEEK_3, now));
        reminderRepository.save(newReminder(user, question, now.plus(90, ChronoUnit.DAYS), ReminderKind.MONTH_3, now));
    }

    private ReviewReminder newReminder(User user, Question question, Instant dueAt, ReminderKind kind, Instant createdAt) {
        ReviewReminder r = new ReviewReminder();
        r.setUser(user);
        r.setQuestion(question);
        r.setDueAt(dueAt);
        r.setKind(kind);
        r.setStatus(ReminderStatus.PENDING);
        r.setCreatedAt(createdAt);
        r.setDoneAt(null);
        return r;
    }
}
