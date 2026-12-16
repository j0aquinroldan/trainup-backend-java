package com.joaquin_roldan.trainup_v2.controller;

import com.joaquin_roldan.trainup_v2.dtos.user.UpdateUserRequest;
import com.joaquin_roldan.trainup_v2.dtos.user.UserDTO;
import com.joaquin_roldan.trainup_v2.dtos.user.UserProfileDTO;
import com.joaquin_roldan.trainup_v2.model.User;
import com.joaquin_roldan.trainup_v2.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    /**
        returns a dto with the user information, must be changed to return less information before making it public
    */
//    @GetMapping("/{id}")
//    public ResponseEntity<UserDTO> getUser(@PathVariable Long id){
//        UserDTO user = userService.getByID(id);
//        return ResponseEntity.ok(user);
//    }

    @PatchMapping("/me")
    public ResponseEntity<UserDTO> update(@AuthenticationPrincipal User user, @Valid  @RequestBody UpdateUserRequest userRequest){
        UserDTO updatedUser = userService.updateUser(user.getId(), userRequest);
        return ResponseEntity.ok(updatedUser);
    }

    @GetMapping("/me")
    public ResponseEntity<UserProfileDTO> getCurrentUser(@AuthenticationPrincipal User user){
        return ResponseEntity.ok(userService.currentUser(user));
    }
}
