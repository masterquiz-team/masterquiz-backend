package quizz.service;

import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import quizz.dto.answerattempt.AnswerAttemptDto;
import quizz.dto.answerattempt.AnswerAttemptRequestDto;
import quizz.exception.EntityNotFoundException;
import quizz.exception.InvalidQuizAttemptStateException;
import quizz.exception.QuestionAlreadyAnsweredException;
import quizz.mapper.AnswerAttemptMapper;
import quizz.model.Answer;
import quizz.model.AnswerAttempt;
import quizz.model.Question;
import quizz.model.QuizAttempt;
import quizz.model.Status;
import quizz.repository.AnswerAttemptRepository;
import quizz.repository.AnswerRepository;
import quizz.repository.QuizAttemptRepository;
import quizz.security.PlayerIdentity;
import quizz.service.interfaces.AnswerAttemptService;

@Service
@RequiredArgsConstructor
public class AnswerAttemptServiceImpl implements AnswerAttemptService {
    private final AnswerAttemptRepository answerAttemptRepository;
    private final QuizAttemptRepository quizAttemptRepository;
    private final AnswerRepository answerRepository;
    private final AnswerAttemptMapper answerAttemptMapper;
    private final QuizAttemptOwnershipChecker quizAttemptOwnershipChecker;

    @Override
    @Transactional
    public AnswerAttemptDto createAnswerAttempt(
            AnswerAttemptRequestDto answerAttemptRequestDto,
            PlayerIdentity identity) {

        QuizAttempt quizAttempt = quizAttemptRepository
                .findById(answerAttemptRequestDto.getQuizAttemptId()).orElseThrow(
                        () -> new EntityNotFoundException("Quiz attempt with id: "
                                + answerAttemptRequestDto.getQuizAttemptId() + " doesn't exist"));

        quizAttemptOwnershipChecker.checkOwnership(quizAttempt, identity);

        if (!quizAttempt.getStatus().equals(Status.IN_PROGRESS)) {
            throw new InvalidQuizAttemptStateException("Quiz attempt has to be in progress");
        }

        Answer answer = answerRepository.findById(answerAttemptRequestDto.getAnswerId())
                .orElseThrow(() -> new EntityNotFoundException("Answer with id: "
                        + answerAttemptRequestDto.getAnswerId() + " doesn't exist"));

        boolean alreadyAnswered = answerAttemptRepository
                .existsByQuizAttemptIdAndAnswerQuestionId(
                        quizAttempt.getId(),
                        answer.getQuestion().getId());

        if (alreadyAnswered) {
            throw new QuestionAlreadyAnsweredException(
                    "User has already answered this question");
        }

        AnswerAttempt answerAttempt = new AnswerAttempt();
        answerAttempt.setAnswer(answer);
        answerAttempt.setAnsweredAt(LocalDateTime.now());
        answerAttempt.setCorrectAnswer(answer.isCorrect());
        answerAttempt.setQuizAttempt(quizAttempt);

        Question question = quizAttempt.getQuiz().getListOfQuestions().stream()
                .filter(q -> answer.getQuestion().getId().equals(q.getId()))
                .findFirst()
                .orElseThrow(() -> new EntityNotFoundException(
                        "Answer doesn't belong to any question"));

        List<Long> answersIds = answerRepository
                .findByQuestionIdAndCorrectTrue(question.getId())
                .stream()
                .map(Answer::getId)
                .toList();

        AnswerAttempt savedAttempt = answerAttemptRepository.save(answerAttempt);

        AnswerAttemptDto answerAttemptDto = answerAttemptMapper.toDto(savedAttempt);
        answerAttemptDto.setQuestionId(question.getId());
        answerAttemptDto.setFeedback(question.getFeedback());
        answerAttemptDto.setCorrectAnswerIds(answersIds);

        return answerAttemptDto;
    }

    @Override
    @Transactional(readOnly = true)
    public List<AnswerAttemptDto> getAnswerAttemptsByQuizAttemptId(
            Long id,
            PlayerIdentity identity) {
        QuizAttempt quizAttempt = quizAttemptRepository.findById(id).orElseThrow(
                () -> new EntityNotFoundException(
                        "Quiz attempt with id: " + id + " doesn't exist"));

        quizAttemptOwnershipChecker.checkOwnership(quizAttempt, identity);

        List<AnswerAttempt> answerAttempts = answerAttemptRepository
                .findByQuizAttemptId(quizAttempt.getId());

        return answerAttempts.stream()
                .map(answerAttemptMapper::toDto)
                .toList();
    }

}
