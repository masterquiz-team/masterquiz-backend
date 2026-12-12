package quizz.service.interfaces;

import quizz.dto.user.UserDto;
import quizz.dto.user.UserUpdateDto;
import quizz.security.PlayerIdentity;

public interface UserService {

    UserDto getProfile(PlayerIdentity identity);

    UserDto updateProfile(PlayerIdentity identity, UserUpdateDto userUpdateDto);

    void deleteProfile(PlayerIdentity identity);
}
