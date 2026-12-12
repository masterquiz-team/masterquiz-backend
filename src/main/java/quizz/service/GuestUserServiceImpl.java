package quizz.service;

import java.time.LocalDateTime;
import java.util.Random;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import quizz.config.JwtUtil;
import quizz.dto.guestuser.GuestLoginResponseDto;
import quizz.dto.guestuser.GuestUserDto;
import quizz.mapper.GuestUserMapper;
import quizz.model.Avatar;
import quizz.model.GuestUser;
import quizz.model.Role;
import quizz.repository.GuestUserRepository;
import quizz.security.PlayerType;
import quizz.service.interfaces.GuestUserService;

@RequiredArgsConstructor
@Service
public class GuestUserServiceImpl implements GuestUserService {
    private final GuestUserRepository userRepository;
    private final GuestUserMapper guestUserMapper;
    private final JwtUtil jwtUtil;
    private final Random random;

    @Override
    public GuestLoginResponseDto createGuestUser() {
        String nickname;
        do {
            nickname = "guest_" + random.nextInt(1000000);
        } while (userRepository.existsByNickname(nickname));

        GuestUser guestUser = new GuestUser();
        guestUser.setAvatar(Avatar.AVATAR_1);
        guestUser.setRole(Role.GUEST);
        guestUser.setNickname(nickname);
        guestUser.setScore(0);
        guestUser.setTotalGamesPlayed(0);
        guestUser.setCreatedAt(LocalDateTime.now());
        GuestUser savedUser = userRepository.save(guestUser);
        GuestUserDto guestUserDto = guestUserMapper.toDto(savedUser);

        String token = jwtUtil.createToken(savedUser, savedUser.getId(), PlayerType.GUEST);

        GuestLoginResponseDto guestLoginResponseDto = new GuestLoginResponseDto();
        guestLoginResponseDto.setGuestUserDto(guestUserDto);
        guestLoginResponseDto.setToken(token);

        return guestLoginResponseDto;
    }
}
