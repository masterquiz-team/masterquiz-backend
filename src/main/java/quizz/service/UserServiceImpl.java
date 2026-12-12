package quizz.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import quizz.dto.user.UserDto;
import quizz.dto.user.UserUpdateDto;
import quizz.exception.EntityNotFoundException;
import quizz.exception.UnauthorizedAccessException;
import quizz.mapper.UserMapper;
import quizz.model.User;
import quizz.repository.UserRepository;
import quizz.security.PlayerIdentity;
import quizz.security.PlayerType;
import quizz.service.interfaces.UserService;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;
    private final UserMapper userMapper;

    @Override
    @Transactional(readOnly = true)
    public UserDto getProfile(PlayerIdentity identity) {
        User user = findUser(identity);
        return userMapper.toDto(user);
    }

    @Override
    @Transactional
    public UserDto updateProfile(PlayerIdentity identity, UserUpdateDto userUpdateDto) {
        User user = findUser(identity);
        if (!user.getEmail().equals(userUpdateDto.getEmail())) {
            throw new UnauthorizedAccessException("You have no permission");
        }
        userMapper.update(userUpdateDto, user);
        return userMapper.toDto(user);
    }

    @Override
    @Transactional
    public void deleteProfile(PlayerIdentity identity) {
        User user = findUser(identity);
        userRepository.delete(user);
    }

    private User findUser(PlayerIdentity identity) {
        if (identity == null || identity.id() == null || identity.type() != PlayerType.USER) {
            throw new UnauthorizedAccessException("Invalid user identity");
        }

        return userRepository.findById(identity.id()).orElseThrow(
                () -> new EntityNotFoundException("User with id: "
                        + identity.id() + " doesn't exist"));
    }
}
