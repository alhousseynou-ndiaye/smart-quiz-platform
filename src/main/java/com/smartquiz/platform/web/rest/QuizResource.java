package com.smartquiz.platform.web.rest;

import com.smartquiz.platform.domain.Question;
import com.smartquiz.platform.domain.User;
import com.smartquiz.platform.repository.UserRepository;
import com.smartquiz.platform.security.SecurityUtils;
import com.smartquiz.platform.service.QuizService;
import java.util.Optional;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/quiz")
public class QuizResource {

    private final QuizService quizService;
    private final UserRepository userRepository;

    public QuizResource(QuizService quizService, UserRepository userRepository) {
        this.quizService = quizService;
        this.userRepository = userRepository;
    }

    @GetMapping("/next")
    public ResponseEntity<Question> getNextQuestion(@RequestParam Long subjectId) {
        String login = SecurityUtils.getCurrentUserLogin().orElseThrow();
        User user = userRepository.findOneByLogin(login).orElseThrow();

        Optional<Question> question = quizService.getNextQuestion(user, subjectId);

        return question.map(ResponseEntity::ok).orElse(ResponseEntity.noContent().build());
    }
}
