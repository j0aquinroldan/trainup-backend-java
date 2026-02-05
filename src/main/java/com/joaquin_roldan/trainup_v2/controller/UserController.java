package com.joaquin_roldan.trainup_v2.controller;

import com.joaquin_roldan.trainup_v2.dtos.user.UpdateUserRequest;
import com.joaquin_roldan.trainup_v2.dtos.user.UserDTO;
import com.joaquin_roldan.trainup_v2.dtos.user.UserMapper;
import com.joaquin_roldan.trainup_v2.model.User;
import com.joaquin_roldan.trainup_v2.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/{id}")
    public ResponseEntity<UserDTO> getUser(@PathVariable Long id){
        UserDTO user = userService.getByID(id);
        return ResponseEntity.ok(user);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<UserDTO> update(@PathVariable Long id, @RequestBody UpdateUserRequest user){ //el id sacarlo del token una vez implementado
        UserDTO updatedUser = userService.updateUser(id, user);
        return ResponseEntity.ok(updatedUser);
    }

    @GetMapping
    public ResponseEntity<UserDTO> getCurrentUser(@AuthenticationPrincipal User user){
        return ResponseEntity.ok(UserMapper.toDTO(user));
    }
}
