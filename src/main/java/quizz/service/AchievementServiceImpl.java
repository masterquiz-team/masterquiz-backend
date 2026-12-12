package quizz.service;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import quizz.dto.achievement.AchievementDto;
import quizz.dto.achievement.AchievementRequestDto;
import quizz.exception.EntityFoundException;
import quizz.exception.EntityNotFoundException;
import quizz.mapper.AchievementMapper;
import quizz.model.Achievement;
import quizz.repository.AchievementRepository;
import quizz.service.interfaces.AchievementService;

@Service
@RequiredArgsConstructor
public class AchievementServiceImpl implements AchievementService {
    private final AchievementRepository achievementRepository;
    private final AchievementMapper achievementMapper;

    @Override
    @Transactional
    public AchievementDto createAchievement(AchievementRequestDto requestDto) {
        if (achievementRepository.existsByTitle(requestDto.getTitle())) {
            throw new EntityFoundException("Achievement with title: " + requestDto.getTitle()
                    + " already exists");
        }

        Achievement achievement = achievementMapper.toModel(requestDto);
        Achievement saved = achievementRepository.save(achievement);

        return achievementMapper.toDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public AchievementDto getAchievementById(Long id) {
        Achievement achievement = findAchievement(id);

        return achievementMapper.toDto(achievement);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AchievementDto> getAllAchievements() {
        return achievementRepository.findAll().stream()
                .map(achievementMapper::toDto)
                .toList();
    }

    @Override
    @Transactional
    public void deleteAchievementById(Long id) {
        Achievement achievement = achievementRepository.findById(id).orElseThrow(
                () -> new EntityNotFoundException("Achievement with id: " + id
                        + " doesn't exist"));
        achievementRepository.delete(achievement);
    }

    private Achievement findAchievement(Long id) {
        return achievementRepository.findById(id).orElseThrow(
                () -> new EntityNotFoundException("Achievement with id: "
                        + id + " doesnt exist"));
    }
}
