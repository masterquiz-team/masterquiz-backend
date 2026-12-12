package quizz.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import quizz.dto.quizattempt.QuizAttemptDto;
import quizz.dto.quizattempt.QuizAttemptRandomRequestDto;
import quizz.exception.EntityNotFoundException;
import quizz.exception.InvalidQuizAttemptStateException;
import quizz.mapper.QuizAttemptMapper;
import quizz.model.Category;
import quizz.model.Difficulty;
import quizz.model.GamesByCategoryResult;
import quizz.model.GuestUser;
import quizz.model.Level;
import quizz.model.PlayerStats;
import quizz.model.Question;
import quizz.model.Quiz;
import quizz.model.QuizAttempt;
import quizz.model.Status;
import quizz.model.User;
import quizz.repository.AnswerAttemptRepository;
import quizz.repository.CategoryRepository;
import quizz.repository.GamesByCategoryResultRepository;
import quizz.repository.GuestUserRepository;
import quizz.repository.QuestionRepository;
import quizz.repository.QuizAttemptRepository;
import quizz.repository.QuizRepository;
import quizz.repository.UserRepository;
import quizz.security.PlayerIdentity;
import quizz.security.PlayerType;
import quizz.service.interfaces.AchievementEvaluator;
import quizz.service.interfaces.QuizAttemptService;

@Service
@RequiredArgsConstructor
public class QuizAttemptServiceImpl implements QuizAttemptService {
    private final QuizAttemptRepository attemptRepository;
    private final QuizAttemptMapper quizAttemptMapper;
    private final QuizRepository quizRepository;
    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final QuestionRepository questionRepository;
    private final GamesByCategoryResultRepository gamesByCategoryResultRepository;
    private final GuestUserRepository guestUserRepository;
    private final AchievementEvaluator achievementEvaluator;
    private final AnswerAttemptRepository answerAttemptRepository;
    private final QuizAttemptOwnershipChecker quizAttemptOwnershipChecker;

    @Override
    @Transactional
    public QuizAttemptDto createQuizAttempt(Long quizId,
                                            PlayerIdentity identity) {
        Quiz quiz = quizRepository.findById(quizId).orElseThrow(
                () -> new EntityNotFoundException(
                        "Quiz with id: " + quizId + " doesn't exist"));

        Optional<User> user = identity.type() == PlayerType.USER
                ? userRepository.findById(identity.id())
                : Optional.empty();
        Optional<GuestUser> guestUser = identity.type() == PlayerType.GUEST
                ? guestUserRepository.findById(identity.id())
                : Optional.empty();

        QuizAttempt quizAttempt = createQuizAttemptMethod(user, guestUser, quiz);

        return quizAttemptMapper.toDto(quizAttempt);
    }

    @Override
    @Transactional
    public QuizAttemptDto createQuizAttemptWithRandomQuestions(
            QuizAttemptRandomRequestDto requestDto,
            PlayerIdentity identity) {

        Category categoryName = categoryRepository.findByName(requestDto.getCategory())
                .orElseThrow(() -> new EntityNotFoundException("Category name: "
                        + requestDto.getCategory() + " doesn't exist"));

        if (!isDifficultyValid(requestDto.getDifficulty())) {
            throw new EntityNotFoundException("Difficulty name: " + requestDto.getDifficulty()
                    + " doesn't exist");
        }

        Difficulty difficultyName = Difficulty.valueOf(requestDto.getDifficulty().toUpperCase());
        List<Question> listOfQuestions = questionRepository
                .findByDifficultyAndCategory(difficultyName, categoryName);
        Collections.shuffle(listOfQuestions);

        List<Question> randomizedQuestions = listOfQuestions.stream()
                .limit(10)
                .toList();

        Quiz quiz = new Quiz();
        quiz.setCategory(categoryName);
        quiz.setDifficulty(difficultyName);
        quiz.setTitle(requestDto.getQuizTitle());
        quiz.setListOfQuestions(randomizedQuestions);

        Quiz savedQuiz = quizRepository.save(quiz);

        Optional<User> user = identity.type() == PlayerType.USER
                ? userRepository.findById(identity.id())
                : Optional.empty();
        Optional<GuestUser> guestUser = identity.type() == PlayerType.GUEST
                ? guestUserRepository.findById(identity.id())
                : Optional.empty();

        QuizAttempt quizAttempt = createQuizAttemptMethod(user, guestUser, savedQuiz);

        return quizAttemptMapper.toDto(quizAttempt);
    }

    @Override
    @Transactional(readOnly = true)
    public QuizAttemptDto getQuizAttempt(Long id, PlayerIdentity identity) {
        QuizAttempt quizAttempt = attemptRepository.findById(id).orElseThrow(
                () -> new EntityNotFoundException(
                        "Quiz attempt with id: " + id + " doesn't exist"));

        quizAttemptOwnershipChecker.checkOwnership(quizAttempt, identity);

        return quizAttemptMapper.toDto(quizAttempt);
    }

    @Override
    @Transactional
    public QuizAttemptDto finishQuizAttempt(Long id, PlayerIdentity identity) {
        QuizAttempt quizAttempt = attemptRepository.findById(id).orElseThrow(
                () -> new EntityNotFoundException(
                        "Quiz attempt with id: " + id + " doesn't exist"));

        quizAttemptOwnershipChecker.checkOwnership(quizAttempt, identity);

        if (!quizAttempt.getStatus().equals(Status.IN_PROGRESS)) {
            throw new InvalidQuizAttemptStateException("Quiz status is not in progress");
        }

        Optional<User> user = Optional.ofNullable(quizAttempt.getUser());
        Optional<GuestUser> guestUser = Optional.ofNullable(quizAttempt.getGuestUser());

        int correctAnswers = answerAttemptRepository
                .countByQuizAttemptIdAndCorrectAnswerTrue(quizAttempt.getId());

        int finalScore = correctAnswers * quizAttempt.getQuiz().getDifficulty().getPoints();

        PlayerStats player = user.isPresent() ? user.get() : guestUser.orElseThrow();
        player.setTotalGamesPlayed(player.getTotalGamesPlayed() + 1);
        player.setScore(player.getScore() + finalScore);

        GamesByCategoryResult result;
        if (user.isPresent()) {
            User unwrappedUser = user.get();

            Level level = Level.fromScore(unwrappedUser.getScore());
            unwrappedUser.setLevel(level);
            LocalDate today = LocalDate.now();

            if (unwrappedUser.getStreak() == 0) {
                unwrappedUser.setStreak(1);
                unwrappedUser.setLastTimePlayed(LocalDate.now());
            } else if (unwrappedUser.getLastTimePlayed().plusDays(1).equals(today)) {
                unwrappedUser.setStreak(unwrappedUser.getStreak() + 1);
                unwrappedUser.setLastTimePlayed(LocalDate.now());
            } else if (unwrappedUser.getLastTimePlayed().plusDays(1).isBefore(today)) {
                unwrappedUser.setStreak(1);
                unwrappedUser.setLastTimePlayed(LocalDate.now());
            }

            result = gamesByCategoryResultRepository
                    .findByCategoryIdAndUserId(
                            quizAttempt.getQuiz().getCategory().getId(),
                            unwrappedUser.getId()).orElseGet(() -> {
                                GamesByCategoryResult userCatResult = new GamesByCategoryResult();
                                userCatResult.setGuestUser(null);
                                userCatResult.setCategoryScore(0);
                                userCatResult.setUser(unwrappedUser);
                                userCatResult.setCategory(quizAttempt.getQuiz().getCategory());
                                userCatResult.setGamesPlayed(0);
                                return gamesByCategoryResultRepository.save(userCatResult);
                            });

        } else {
            GuestUser unwrappedGuestUser = guestUser.get();

            result = gamesByCategoryResultRepository
                    .findByCategoryIdAndGuestUserId(
                            quizAttempt.getQuiz().getCategory().getId(),
                            unwrappedGuestUser.getId()).orElseGet(() -> {

                                GamesByCategoryResult guestCatResult = new GamesByCategoryResult();
                                guestCatResult.setUser(null);
                                guestCatResult.setCategoryScore(0);
                                guestCatResult.setGuestUser(unwrappedGuestUser);
                                guestCatResult.setCategory(quizAttempt.getQuiz().getCategory());
                                guestCatResult.setGamesPlayed(0);
                                return gamesByCategoryResultRepository.save(guestCatResult);
                            });

        }

        result.setGamesPlayed(result.getGamesPlayed() + 1);
        result.setCategoryScore(result.getCategoryScore() + finalScore);

        quizAttempt.setFinishedAt(LocalDateTime.now());
        quizAttempt.setStatus(Status.FINISHED);

        if (user.isPresent()) {
            User finishedBy = user.get();
            achievementEvaluator.checkFirstQuizAchievement(finishedBy);
            achievementEvaluator.checkFiveCategoriesAchievement(finishedBy);
            achievementEvaluator.checkFiveQuizzesOnHardLevelAchievement(finishedBy);
            achievementEvaluator.checkFiftyQuizzesAchievement(finishedBy);
            achievementEvaluator.checkPlayThreeDaysInARow(finishedBy);
            achievementEvaluator.checkAnswerFiveQuestionsCorrectlyInARow(finishedBy);
            achievementEvaluator.checkEightOutOfTenAchievement(
                    finishedBy, correctAnswers);
            achievementEvaluator.checkPerfectScoreAchievement(
                    finishedBy, correctAnswers);
        }

        return quizAttemptMapper.toDto(quizAttempt);
    }

    private QuizAttempt createQuizAttemptMethod(
            Optional<User> user,
            Optional<GuestUser> guestUser,
            Quiz quiz) {

        QuizAttempt quizAttempt = new QuizAttempt();
        quizAttempt.setStatus(Status.IN_PROGRESS);
        quizAttempt.setStartedAt(LocalDateTime.now());
        quizAttempt.setQuiz(quiz);
        if (user.isEmpty() && guestUser.isPresent()) {
            GuestUser unwrappedGuestUser = guestUser.get();
            quizAttempt.setGuestUser(unwrappedGuestUser);
        } else if (user.isPresent() && guestUser.isEmpty()) {
            User unwrappedUser = user.get();
            quizAttempt.setUser(unwrappedUser);
        } else {
            throw new EntityNotFoundException("User/GuestUser both exists or doesnt exist");
        }
        return attemptRepository.save(quizAttempt);
    }

    private boolean isDifficultyValid(String difficulty) {
        try {
            Difficulty.valueOf(difficulty.toUpperCase());
            return true;
        } catch (IllegalArgumentException | NullPointerException ex) {
            return false;
        }
    }

}
