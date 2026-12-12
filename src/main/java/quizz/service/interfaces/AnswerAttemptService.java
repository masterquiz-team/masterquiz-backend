package quizz.service.interfaces;

import java.util.List;
import quizz.dto.answerattempt.AnswerAttemptDto;
import quizz.dto.answerattempt.AnswerAttemptRequestDto;
import quizz.security.PlayerIdentity;

public interface AnswerAttemptService {

    AnswerAttemptDto createAnswerAttempt(
            AnswerAttemptRequestDto answerAttemptRequestDto,
            PlayerIdentity identity);

    List<AnswerAttemptDto> getAnswerAttemptsByQuizAttemptId(Long id, PlayerIdentity identity);
}
