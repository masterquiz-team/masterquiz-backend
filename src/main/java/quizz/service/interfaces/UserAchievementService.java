package quizz.service.interfaces;

import java.util.List;
import quizz.dto.userachievement.UserAchievementDto;
import quizz.model.User;
import quizz.security.PlayerIdentity;

public interface UserAchievementService {
    UserAchievementDto getUserAchievement(Long achievementId, PlayerIdentity identity);

    List<UserAchievementDto> getListOfUserAchievements(PlayerIdentity identity);

    void unlockAchievement(Long achievementId, User user);
}
