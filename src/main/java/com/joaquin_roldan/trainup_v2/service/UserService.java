package com.joaquin_roldan.trainup_v2.service;

import com.joaquin_roldan.trainup_v2.dtos.user.CreateUserDto;
import com.joaquin_roldan.trainup_v2.dtos.user.UpdateUserRequest;
import com.joaquin_roldan.trainup_v2.dtos.user.UserDTO;
import com.joaquin_roldan.trainup_v2.dtos.user.UserProfileDTO;
import com.joaquin_roldan.trainup_v2.model.User;
import org.springframework.security.core.userdetails.UserDetails;

public interface UserService {
    UserDTO getByID(Long id);

    User findEntityByID(Long id);

    UserDTO updateUser(Long userId, UpdateUserRequest userRequest);

    UserDTO createUser(CreateUserDto createUserDto);

    UserDTO createAdminUser(CreateUserDto createUserDto);

    boolean existsByEmail(String email);

    UserDTO findByEmail(String email);

    UserDetails loadUserByUsername(String email);

    UserProfileDTO currentUser(User user);
}
