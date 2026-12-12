package quizz.service;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import quizz.exception.UnauthorizedAccessException;
import quizz.model.GuestUser;
import quizz.model.QuizAttempt;
import quizz.model.User;
import quizz.security.PlayerIdentity;
import quizz.security.PlayerType;

class QuizAttemptOwnershipCheckerTest {
    private final QuizAttemptOwnershipChecker ownershipChecker =
            new QuizAttemptOwnershipChecker();

    @Test
    void checkOwnership_UserOwnsAttempt_DoesNotThrow() {
        User user = new User();
        user.setId(1L);
        QuizAttempt quizAttempt = new QuizAttempt();
        quizAttempt.setUser(user);

        Assertions.assertDoesNotThrow(() -> ownershipChecker.checkOwnership(
                quizAttempt, new PlayerIdentity(1L, PlayerType.USER)));
    }

    @Test
    void checkOwnership_GuestOwnsAttempt_DoesNotThrow() {
        GuestUser guestUser = new GuestUser();
        guestUser.setId(1L);
        QuizAttempt quizAttempt = new QuizAttempt();
        quizAttempt.setGuestUser(guestUser);

        Assertions.assertDoesNotThrow(() -> ownershipChecker.checkOwnership(
                quizAttempt, new PlayerIdentity(1L, PlayerType.GUEST)));
    }

    @Test
    void checkOwnership_SameIdButDifferentType_Throws403() {
        GuestUser guestUser = new GuestUser();
        guestUser.setId(1L);
        QuizAttempt quizAttempt = new QuizAttempt();
        quizAttempt.setGuestUser(guestUser);

        Assertions.assertThrows(UnauthorizedAccessException.class,
                () -> ownershipChecker.checkOwnership(
                        quizAttempt, new PlayerIdentity(1L, PlayerType.USER)));
    }

    @Test
    void checkOwnership_DifferentId_Throws403() {
        User user = new User();
        user.setId(2L);
        QuizAttempt quizAttempt = new QuizAttempt();
        quizAttempt.setUser(user);

        Assertions.assertThrows(UnauthorizedAccessException.class,
                () -> ownershipChecker.checkOwnership(
                        quizAttempt, new PlayerIdentity(1L, PlayerType.USER)));
    }
}