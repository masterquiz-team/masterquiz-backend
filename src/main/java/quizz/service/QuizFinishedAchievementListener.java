package quizz.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import quizz.event.QuizFinishedEvent;
import quizz.service.interfaces.AchievementEvaluator;

@Component
@RequiredArgsConstructor
public class QuizFinishedAchievementListener {
    private final AchievementEvaluator achievementEvaluator;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void handleQuizFinished(QuizFinishedEvent event) {
        achievementEvaluator.checkFirstQuizAchievement(event.user());
        achievementEvaluator.checkFiveCategoriesAchievement(event.user());
        achievementEvaluator.checkFiveQuizzesOnHardLevelAchievement(event.user());
        achievementEvaluator.checkFiftyQuizzesAchievement(event.user());
        achievementEvaluator.checkPlayThreeDaysInARow(event.user());
        achievementEvaluator.checkAnswerFiveQuestionsCorrectlyInARow(event.user());
        achievementEvaluator.checkEightOutOfTenAchievement(
                event.user(), event.correctAnswers());
        achievementEvaluator.checkPerfectScoreAchievement(
                event.user(), event.correctAnswers());
    }
}
