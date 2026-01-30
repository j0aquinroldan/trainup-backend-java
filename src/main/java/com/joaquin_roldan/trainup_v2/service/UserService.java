package com.joaquin_roldan.trainup_v2.service;

import com.joaquin_roldan.trainup_v2.model.User;

public interface UserService {
    User getByID(Long id);

    User updateUser(Long userId, String username, String email);
}
