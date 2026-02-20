package com.joaquin_roldan.trainup_v2.service.impl;

import com.joaquin_roldan.trainup_v2.dtos.user.CreateUserDto;
import com.joaquin_roldan.trainup_v2.dtos.user.UpdateUserRequest;
import com.joaquin_roldan.trainup_v2.dtos.user.UserDTO;
import com.joaquin_roldan.trainup_v2.dtos.user.UserMapper;
import com.joaquin_roldan.trainup_v2.exceptions.DuplicateFieldException;
import com.joaquin_roldan.trainup_v2.exceptions.ResourceNotFoundException;
import com.joaquin_roldan.trainup_v2.model.User;
import com.joaquin_roldan.trainup_v2.repository.UserRepository;
import com.joaquin_roldan.trainup_v2.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserServiceImpl implements UserService, UserDetailsService {

    private final UserRepository userRepo;
    private final PasswordEncoder passwordEncoder;

    @Override
    public UserDTO getByID(Long id) {
        User user = findEntityByID(id);
        return UserMapper.toDTO(user);
    }

    @Override
    public User findEntityByID(Long id) {
        return userRepo.findById(id).orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
    }

    @Override
    @Transactional
    public UserDTO updateUser(Long userId, UpdateUserRequest userRequest) {
        User user = findEntityByID(userId);
        String email = userRequest.email();
        String name = userRequest.displayName();

        if(name!=null && !name.isBlank()){
            user.setDisplayName(name);
        }
        if (email!=null && !email.isBlank() && !email.equals(user.getEmail())){
            if(userRepo.existsByEmail(email)) throw new DuplicateFieldException("Email", email);
            user.setEmail(email);
        }
        return UserMapper.toDTO(user);
    }

    @Transactional
    @Override
    public UserDTO createUser(CreateUserDto createUserDto) {
        User user = UserMapper.fromDTO(createUserDto);
        user.setPassword(passwordEncoder.encode(user.getPassword()));

        try {
            userRepo.saveAndFlush(user);
        } catch (DataIntegrityViolationException e) {
            throw new DuplicateFieldException("Email", createUserDto.email());
        }
        return UserMapper.toDTO(user);
    }

    @Override
    public UserDTO findByEmail(String email) {
        User user = userRepo.findByEmail(email).orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + email));
        return UserMapper.toDTO(user);
    }

    @Override
    public UserDetails loadUserByUsername(String username)  {
        return userRepo.findByEmail(username).orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + username));
    }

    @Override
    public UserDTO currentUser(User user) {
        return UserMapper.toDTO(user);
    }
}
