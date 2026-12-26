package com.joaquin_roldan.trainup_v2.unit.service;

import com.joaquin_roldan.trainup_v2.dtos.user.CreateUserDto;
import com.joaquin_roldan.trainup_v2.dtos.user.UpdateUserRequest;
import com.joaquin_roldan.trainup_v2.dtos.user.UserDTO;
import com.joaquin_roldan.trainup_v2.exceptions.DuplicateFieldException;
import com.joaquin_roldan.trainup_v2.exceptions.ResourceNotFoundException;
import com.joaquin_roldan.trainup_v2.model.Role;
import com.joaquin_roldan.trainup_v2.model.User;
import com.joaquin_roldan.trainup_v2.repository.UserRepository;
import com.joaquin_roldan.trainup_v2.service.impl.UserServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UserServiceImplTest {

    @Mock
    UserRepository userRepo;
    @Mock
    PasswordEncoder encoder;
    @InjectMocks
    UserServiceImpl userServiceImpl;

    private static CreateUserDto defaultUserRequest() {
        return CreateUserDto.builder()
                .displayName("user")
                .email("user@mail.com")
                .password("123")
                .build();
    }

    private static User defaultUser() {
        return User.builder()
                .id(1L)
                .displayName("user")
                .email("user@mail.com")
                .password("123")
                .build();
    }

    @Test
    void createUser_returnsDTO_WhenDataIsValid(){

        when(encoder.encode(any(String.class))).thenReturn("123");
        when(userRepo.saveAndFlush(any(User.class))).thenAnswer(
                invocation -> {
                    User user = invocation.getArgument(0);
                    ReflectionTestUtils.setField(user, "id", 1L);
                    return user;
                });

        UserDTO result = userServiceImpl.createUser(defaultUserRequest());

        verify(encoder, times(1)).encode(any(String.class));
        verify(userRepo, times(1)).saveAndFlush(any(User.class));

        assertEquals(1L,result.id());
        assertEquals("user",result.displayName());
        assertEquals("user@mail.com",result.email());
        assertEquals(Role.USER,result.role());
        assertEquals(List.of(),result.followedRoutines());
    }

    @Test
    void createUser_shouldThrowDuplicateFieldException_whenEmailAlreadyExists(){
        when(userRepo.saveAndFlush(any())).thenThrow(DataIntegrityViolationException.class);

        DuplicateFieldException ex = assertThrows(
                DuplicateFieldException.class,
                ()-> userServiceImpl.createUser(defaultUserRequest()));

        verify(userRepo, times(1)).saveAndFlush(any());
        verifyNoMoreInteractions(userRepo);

        assertEquals("Email 'user@mail.com' already in use",ex.getMessage());
    }

    @Test
    void createAdminUser_assignsAdminRole() {
        when(encoder.encode(any(String.class))).thenReturn("encoded-password");
        when(userRepo.saveAndFlush(any(User.class))).thenAnswer(invocation -> {
            User user = invocation.getArgument(0);
            ReflectionTestUtils.setField(user, "id", 1L);
            return user;
        });

        UserDTO result = userServiceImpl.createAdminUser(defaultUserRequest());

        assertEquals(Role.ADMIN, result.role());
        verify(encoder).encode("123");
        verify(userRepo).saveAndFlush(argThat(user -> user.getRole() == Role.ADMIN));
    }

    @Test
    void existsByEmail_delegatesToRepository() {
        when(userRepo.existsByEmail("user@mail.com")).thenReturn(true);

        assertEquals(true, userServiceImpl.existsByEmail("user@mail.com"));

        verify(userRepo).existsByEmail("user@mail.com");
    }


    @Test
    void getByID_shouldReturnUserDTO_whenIDExists(){
        when(userRepo.findById(1L)).thenReturn(Optional.of(defaultUser()));

        UserDTO result = userServiceImpl.getByID(1L);

        verify(userRepo, times(1)).findById(1L);
        verifyNoMoreInteractions(userRepo);

        assertEquals(1L,result.id());
        assertEquals("user",result.displayName());
        assertEquals("user@mail.com",result.email());
        assertEquals(Role.USER,result.role());
        assertEquals(List.of(),result.followedRoutines());
    }

    @Test
    void getByID_shouldThrowResourceNotFoundException_WhenIDDoesNotExist(){

        when(userRepo.findById(1L)).thenReturn(Optional.empty());

        ResourceNotFoundException ex = assertThrows(
                ResourceNotFoundException.class,
                ()-> userServiceImpl.getByID(1L));

        verify(userRepo, times(1)).findById(1L);
        verifyNoMoreInteractions(userRepo);

        assertEquals("User not found with id: 1",ex.getMessage());
    }

    @Test
    void findByEmail_shouldReturnUserDTO_whenEmailExists(){
        when(userRepo.findByEmail("user@mail.com")).thenReturn(Optional.of(defaultUser()));

        UserDTO result = userServiceImpl.findByEmail("user@mail.com");

        verify(userRepo, times(1)).findByEmail("user@mail.com");
        verifyNoMoreInteractions(userRepo);

        assertEquals(1L,result.id());
        assertEquals("user",result.displayName());
        assertEquals("user@mail.com",result.email());
        assertEquals(Role.USER,result.role());
        assertEquals(List.of(),result.followedRoutines());
    }

    @Test
    void findByEmail_shouldThrowResourceNotFoundException_WhenEmailDoesNotExist(){

        when(userRepo.findByEmail("user@mail.com")).thenReturn(Optional.empty());

        ResourceNotFoundException ex = assertThrows(
                ResourceNotFoundException.class,
                ()-> userServiceImpl.findByEmail("user@mail.com"));

        verify(userRepo, times(1)).findByEmail("user@mail.com");
        verifyNoMoreInteractions(userRepo);

        assertEquals("User not found with email: user@mail.com",ex.getMessage());
    }

    @Test
    void loadUserByUsername_shouldReturnUserDetails_whenEmailExists(){
        when(userRepo.findByEmail("user@mail.com")).thenReturn(Optional.of(defaultUser()));

        UserDetails result = userServiceImpl.loadUserByUsername("user@mail.com");

        List<GrantedAuthority> authorities = List.of(new SimpleGrantedAuthority(Role.USER.name()));

        verify(userRepo, times(1)).findByEmail("user@mail.com");
        verifyNoMoreInteractions(userRepo);

        assertEquals("user@mail.com",result.getUsername());
        assertEquals("123",result.getPassword());
        assertEquals(authorities, result.getAuthorities());
    }

    @Test
    void loadUserByUsername_shouldThrowResourceNotFoundException_WhenEmailDoesNotExist(){

        when(userRepo.findByEmail("user@mail.com")).thenReturn(Optional.empty());

        ResourceNotFoundException ex = assertThrows(
                ResourceNotFoundException.class,
                ()-> userServiceImpl.loadUserByUsername("user@mail.com"));

        verify(userRepo, times(1)).findByEmail("user@mail.com");
        verifyNoMoreInteractions(userRepo);

        assertEquals("User not found with email: user@mail.com",ex.getMessage());
    }


    @Test
    void update_shouldThrowResourceNotFoundException_WhenIDDoesNotExist(){
        UpdateUserRequest req = new UpdateUserRequest("new name",null);
        when(userRepo.findById(1L)).thenReturn(Optional.empty());

        ResourceNotFoundException ex = assertThrows(
                ResourceNotFoundException.class,
                ()-> userServiceImpl.updateUser(1L, req));

        verify(userRepo, times(1)).findById(1L);
        verifyNoMoreInteractions(userRepo);
        assertEquals("User not found with id: 1",ex.getMessage());
    }

    @Test
    void update_shouldThrowDuplicateFieldException_whenEmailAlreadyExists(){
        UpdateUserRequest req = new UpdateUserRequest(null,"new@mail.com");
        when(userRepo.findById(1L)).thenReturn(Optional.of(defaultUser()));
        when(userRepo.existsByEmail("new@mail.com")).thenReturn(true);

        DuplicateFieldException ex = assertThrows(
                DuplicateFieldException.class,
                ()-> userServiceImpl.updateUser(1L, req));

        verify(userRepo, times(1)).findById(1L);
        verify(userRepo, times(1)).existsByEmail("new@mail.com");
        verifyNoMoreInteractions(userRepo);
        assertEquals("Email 'new@mail.com' already in use",ex.getMessage());
    }

    @Test
    void update_shouldOnlyUpdateName_whenOnlyNameIsSent(){
        UpdateUserRequest req = new UpdateUserRequest("new name",null);
        when(userRepo.findById(1L)).thenReturn(Optional.of(defaultUser()));

        UserDTO result = userServiceImpl.updateUser(1L, req);

        verify(userRepo, times(1)).findById(1L);
        verifyNoMoreInteractions(userRepo);
        assertEquals("new name", result.displayName());
        assertEquals("user@mail.com", result.email());
    }

    @Test
    void update_shouldOnlyUpdateMail_whenOnlyMailIsSent(){
        UpdateUserRequest req = new UpdateUserRequest(null,"new@mail.com");
        when(userRepo.findById(1L)).thenReturn(Optional.of(defaultUser()));
        when(userRepo.existsByEmail("new@mail.com")).thenReturn(false);

        UserDTO result = userServiceImpl.updateUser(1L, req);

        verify(userRepo, times(1)).findById(1L);
        verify(userRepo, times(1)).existsByEmail("new@mail.com");
        verifyNoMoreInteractions(userRepo);
        assertEquals("user", result.displayName());
        assertEquals("new@mail.com", result.email());
    }

    @Test
    void update_shouldNotUpdate_whenFieldsAreBlank(){
        UpdateUserRequest req = new UpdateUserRequest("","");
        when(userRepo.findById(1L)).thenReturn(Optional.of(defaultUser()));

        UserDTO result = userServiceImpl.updateUser(1L, req);

        verify(userRepo, times(1)).findById(1L);
        verifyNoMoreInteractions(userRepo);
        assertEquals("user", result.displayName());
        assertEquals("user@mail.com", result.email());
    }

    @Test
    void update_shouldNotUpdateMail_whenSameMailIsSent(){
        UpdateUserRequest req = new UpdateUserRequest(null,"user@mail.com");
        when(userRepo.findById(1L)).thenReturn(Optional.of(defaultUser()));

        UserDTO result = userServiceImpl.updateUser(1L, req);

        verify(userRepo, times(1)).findById(1L);
        verifyNoMoreInteractions(userRepo);
        assertEquals("user", result.displayName());
        assertEquals("user@mail.com", result.email());
    }
}
