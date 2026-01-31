package com.joaquin_roldan.trainup_v2.service;

import com.joaquin_roldan.trainup_v2.dtos.user.UpdateUserRequest;
import com.joaquin_roldan.trainup_v2.dtos.user.UserDTO;

public interface UserService {
    UserDTO getByID(Long id);

    UserDTO updateUser(Long userId, UpdateUserRequest userRequest);
}
