package quizz.service;

import org.springframework.stereotype.Component;
import quizz.exception.UnauthorizedAccessException;
import quizz.model.QuizAttempt;
import quizz.security.PlayerIdentity;

@Component
public class QuizAttemptOwnershipChecker {

    public void checkOwnership(QuizAttempt quizAttempt, PlayerIdentity identity) {
        if (quizAttempt == null || identity == null
                || identity.id() == null || identity.type() == null) {
            throw new UnauthorizedAccessException("Invalid user identity");
        }

        boolean ownsAttempt = switch (identity.type()) {
            case USER -> quizAttempt.getGuestUser() == null
                    && quizAttempt.getUser() != null
                    && identity.id().equals(quizAttempt.getUser().getId());
            case GUEST -> quizAttempt.getUser() == null
                    && quizAttempt.getGuestUser() != null
                    && identity.id().equals(quizAttempt.getGuestUser().getId());
        };

        if (!ownsAttempt) {
            throw new UnauthorizedAccessException("You have no permission");
        }
    }
}
