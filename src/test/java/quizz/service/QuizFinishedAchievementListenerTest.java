package quizz.service;

import static org.mockito.Mockito.verify;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import quizz.event.QuizFinishedEvent;
import quizz.model.User;
import quizz.service.interfaces.AchievementEvaluator;

@ExtendWith(MockitoExtension.class)
class QuizFinishedAchievementListenerTest {
    private static final int CORRECT_ANSWERS = 8;

    @Mock
    private AchievementEvaluator achievementEvaluator;
    @InjectMocks
    private QuizFinishedAchievementListener listener;

    @Test
    void handleQuizFinished_DelegatesAllAchievementChecks() {
        User user = new User();
        QuizFinishedEvent event = new QuizFinishedEvent(user, CORRECT_ANSWERS);

        listener.handleQuizFinished(event);

        verify(achievementEvaluator).checkFirstQuizAchievement(user);
        verify(achievementEvaluator).checkFiveCategoriesAchievement(user);
        verify(achievementEvaluator).checkFiveQuizzesOnHardLevelAchievement(user);
        verify(achievementEvaluator).checkFiftyQuizzesAchievement(user);
        verify(achievementEvaluator).checkPlayThreeDaysInARow(user);
        verify(achievementEvaluator).checkAnswerFiveQuestionsCorrectlyInARow(user);
        verify(achievementEvaluator).checkEightOutOfTenAchievement(user, CORRECT_ANSWERS);
        verify(achievementEvaluator).checkPerfectScoreAchievement(user, CORRECT_ANSWERS);
    }
}