package com.joaquin_roldan.trainup_v2.service.impl;

import com.joaquin_roldan.trainup_v2.dtos.user.UpdateUserRequest;
import com.joaquin_roldan.trainup_v2.dtos.user.UserDTO;
import com.joaquin_roldan.trainup_v2.exceptions.DuplicateEmailException;
import com.joaquin_roldan.trainup_v2.exceptions.ResourceNotFoundException;
import com.joaquin_roldan.trainup_v2.model.User;
import com.joaquin_roldan.trainup_v2.repository.UserRepository;
import com.joaquin_roldan.trainup_v2.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserServiceImpl implements UserService {

    private final UserRepository userRepo;


    @Override
    public UserDTO getByID(Long id) {
        User user = findById(id);
        return UserDTO.from(user);
    }

    private User findById(Long id) {
        return userRepo.findById(id).orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
    }

    @Override
    @Transactional
    public UserDTO updateUser(Long userId, UpdateUserRequest userRequest) {
        User user = findById(userId);
        String email = userRequest.email();
        String name = userRequest.name();

        if(name!=null){
            user.setUsername(name);
        }
        if (email!=null && !email.equals(user.getEmail())){
            if(userRepo.existsByEmail(email)) throw new DuplicateEmailException("Email already in use");
            user.setEmail(email);
        }
        return UserDTO.from(user);
    }
}
