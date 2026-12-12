package quizz.service.interfaces;

import quizz.dto.quizattempt.QuizAttemptDto;
import quizz.dto.quizattempt.QuizAttemptRandomRequestDto;
import quizz.security.PlayerIdentity;

public interface QuizAttemptService {
    QuizAttemptDto createQuizAttempt(Long quizId, PlayerIdentity identity);

    QuizAttemptDto createQuizAttemptWithRandomQuestions(
            QuizAttemptRandomRequestDto quizAttemptRandomRequestDto,
            PlayerIdentity identity);

    QuizAttemptDto getQuizAttempt(Long id, PlayerIdentity identity);

    QuizAttemptDto finishQuizAttempt(Long id, PlayerIdentity identity);
}
