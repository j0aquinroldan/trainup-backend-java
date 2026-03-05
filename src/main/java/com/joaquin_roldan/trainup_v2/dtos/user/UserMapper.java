package com.joaquin_roldan.trainup_v2.dtos.user;

import com.joaquin_roldan.trainup_v2.dtos.routineTracking.RoutineTrackingMapper;
import com.joaquin_roldan.trainup_v2.model.Role;
import com.joaquin_roldan.trainup_v2.model.User;
import org.springframework.web.util.HtmlUtils;

public class UserMapper {

    public static User fromDTO(CreateUserDto userDto){
        return User.builder().
                displayName(userDto.displayName())
                .email(userDto.email())
                .password(userDto.password())
                .role(Role.USER)
                .build();
    }

    public static UserDTO toDTO(User user){
        return new UserDTO(
                user.getId(),
                HtmlUtils.htmlEscape(user.getDisplayName()),
                HtmlUtils.htmlEscape(user.getEmail()),
                user.getRole(),
                user.getFollowedRoutines().stream().map(RoutineTrackingMapper::toDTO).toList()
        );
    }

    public static UserProfileDTO toProfileDTO(User user) {
        return new UserProfileDTO(
                user.getId(),
                user.getDisplayName(),
                user.getEmail(),
                user.getRole(),
                user.getFollowedRoutines().stream().map(RoutineTrackingMapper::toSimpleRoutineTrackingDTO).toList()
        );
    }
}
