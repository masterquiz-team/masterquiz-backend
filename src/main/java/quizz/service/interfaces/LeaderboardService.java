package quizz.service.interfaces;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import quizz.dto.leaderboard.MyStatsDto;
import quizz.dto.leaderboard.TotalScoreByCategoryDto;
import quizz.dto.leaderboard.TotalScoreStatsDto;
import quizz.security.PlayerIdentity;

public interface LeaderboardService {
    MyStatsDto showMyStats(Long id, PlayerIdentity identity);

    Page<TotalScoreStatsDto> showPageOfStats(PlayerIdentity identity, Pageable pageable);

    Page<TotalScoreByCategoryDto> showStatsOfCategory(
            Long categoryId,
            PlayerIdentity identity,
            Pageable pageable);
}
