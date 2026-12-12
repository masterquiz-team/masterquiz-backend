package quizz.service;

import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import quizz.dto.userachievement.UserAchievementDto;
import quizz.exception.EntityNotFoundException;
import quizz.exception.UnauthorizedAccessException;
import quizz.mapper.UserAchievementMapper;
import quizz.model.Achievement;
import quizz.model.User;
import quizz.model.UserAchievement;
import quizz.repository.AchievementRepository;
import quizz.repository.UserAchievementRepository;
import quizz.security.PlayerIdentity;
import quizz.security.PlayerType;
import quizz.service.interfaces.UserAchievementService;

@Service
@RequiredArgsConstructor
public class UserAchievementServiceImpl implements UserAchievementService {
    private final UserAchievementRepository userAchievementRepository;
    private final AchievementRepository achievementRepository;
    private final UserAchievementMapper userAchievementMapper;

    @Override
    @Transactional(readOnly = true)
    public UserAchievementDto getUserAchievement(
            Long achievementId,
            PlayerIdentity identity) {
        validateUserIdentity(identity);
        achievementExists(achievementId);

        UserAchievement achievement = userAchievementRepository
                .findByUserIdAndAchievementId(identity.id(), achievementId).orElseThrow(
                        () -> new EntityNotFoundException("Player with id: " + identity.id()
                                + " doesn't have this achievement yet"));

        return userAchievementMapper.toDto(achievement);
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserAchievementDto> getListOfUserAchievements(PlayerIdentity identity) {
        validateUserIdentity(identity);

        return userAchievementRepository.findAllByUserId(identity.id()).stream()
                .map(userAchievementMapper::toDto)
                .toList();
    }

    @Override
    @Transactional
    public void unlockAchievement(Long achievementId, User user) {
        Achievement achievement = achievementExists(achievementId);

        if (userAchievementRepository.findByUserIdAndAchievementId(user.getId(), achievementId)
                .isPresent()) {
            return;
        }
        UserAchievement userAchievement = new UserAchievement();
        userAchievement.setAchievement(achievement);
        userAchievement.setUser(user);
        userAchievement.setUnlockedAt(LocalDateTime.now());
        userAchievementRepository.save(userAchievement);
    }

    private Achievement achievementExists(Long achievementId) {
        return achievementRepository.findById(achievementId).orElseThrow(
                () -> new EntityNotFoundException("Achievement with id: "
                        + achievementId + " doesn't exist"));
    }

    private void validateUserIdentity(PlayerIdentity identity) {
        if (identity == null || identity.id() == null || identity.type() != PlayerType.USER) {
            throw new UnauthorizedAccessException("You have no access");
        }
    }
}
