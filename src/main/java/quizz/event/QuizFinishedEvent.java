package quizz.event;

import quizz.model.User;

public record QuizFinishedEvent(User user, int correctAnswers) {
}
