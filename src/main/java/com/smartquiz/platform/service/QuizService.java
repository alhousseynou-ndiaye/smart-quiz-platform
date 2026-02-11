package com.smartquiz.platform.service;

import com.smartquiz.platform.domain.Question;
import com.smartquiz.platform.domain.ReviewReminder;
import com.smartquiz.platform.domain.User;
import com.smartquiz.platform.domain.UserStats;
import com.smartquiz.platform.domain.enumeration.ReminderStatus;
import com.smartquiz.platform.repository.QuestionRepository;
import com.smartquiz.platform.repository.ReviewReminderRepository;
import com.smartquiz.platform.repository.UserStatsRepository;
import java.time.Instant;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class QuizService {

    private final QuestionRepository questionRepository;
    private final ReviewReminderRepository reminderRepository;
    private final UserStatsRepository userStatsRepository;

    public QuizService(
        QuestionRepository questionRepository,
        ReviewReminderRepository reminderRepository,
        UserStatsRepository userStatsRepository
    ) {
        this.questionRepository = questionRepository;
        this.reminderRepository = reminderRepository;
        this.userStatsRepository = userStatsRepository;
    }

    /**
     * Algorithme :
     * 1) Vérifie s’il existe un reminder PENDING dû
     * 2) Sinon retourne question selon difficulté actuelle
     */
    @Transactional(readOnly = true)
    public Optional<Question> getNextQuestion(User user, Long subjectId) {
        // 1️⃣ Chercher reminder en retard
        Optional<ReviewReminder> dueReminder = reminderRepository.findFirstByUserIdAndStatusAndDueAtBefore(
            user.getId(),
            ReminderStatus.PENDING,
            Instant.now()
        );

        if (dueReminder.isPresent()) {
            return Optional.of(dueReminder.get().getQuestion());
        }

        // 2️⃣ Sinon utiliser difficulté actuelle
        Optional<UserStats> stats = userStatsRepository.findByUserIdAndSubjectId(user.getId(), subjectId);

        int difficulty = stats.map(UserStats::getCurrentDifficulty).orElse(1);

        return questionRepository.findFirstBySubjectIdAndDifficultyAndActiveTrue(subjectId, difficulty);
    }
}
