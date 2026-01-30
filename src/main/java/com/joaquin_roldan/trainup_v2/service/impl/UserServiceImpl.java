package com.joaquin_roldan.trainup_v2.service.impl;

import com.joaquin_roldan.trainup_v2.exceptions.DuplicateEmailException;
import com.joaquin_roldan.trainup_v2.exceptions.ResourceNotFoundException;
import com.joaquin_roldan.trainup_v2.model.User;
import com.joaquin_roldan.trainup_v2.repository.UserRepository;
import com.joaquin_roldan.trainup_v2.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service

@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepo;


    @Override
    public User getByID(Long id) {
        return userRepo.findById(id).orElseThrow(()-> new ResourceNotFoundException("User not found with id: " + id));
    }

    @Override
    public User updateUser(Long userId, String username, String email) {
        User user = getByID(userId);

        if(username!=null){
            user.setUsername(username);
        }
        if (email!=null && !email.equals(user.getEmail())){
            if(userRepo.existsByEmail(email)) throw new DuplicateEmailException("Email already in use");
            user.setEmail(email);
        }
        return userRepo.save(user);
    }
}
