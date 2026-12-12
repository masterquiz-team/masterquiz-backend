package quizz.service.interfaces;

import java.util.List;
import quizz.dto.achievement.AchievementDto;
import quizz.dto.achievement.AchievementRequestDto;

public interface AchievementService {
    AchievementDto createAchievement(AchievementRequestDto requestDto);

    AchievementDto getAchievementById(Long id);

    List<AchievementDto> getAllAchievements();

    void deleteAchievementById(Long id);
}
