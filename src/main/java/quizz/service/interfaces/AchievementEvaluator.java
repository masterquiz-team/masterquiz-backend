package quizz.service.interfaces;

import quizz.model.User;

public interface AchievementEvaluator {
    void checkFirstQuizAchievement(User user);

    void checkPerfectScoreAchievement(User user, int score);

    void checkFiveCategoriesAchievement(User user);

    void checkEightOutOfTenAchievement(User user, int score);

    void checkFiveQuizzesOnHardLevelAchievement(User user);

    void checkFiftyQuizzesAchievement(User user);

    void checkPlayThreeDaysInARow(User user);

    void checkAnswerFiveQuestionsCorrectlyInARow(User user);
}
