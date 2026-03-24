package com.joaquin_roldan.trainup_v2.integration.repository;

import com.joaquin_roldan.trainup_v2.base.BaseContainerTest;
import com.joaquin_roldan.trainup_v2.model.User;
import com.joaquin_roldan.trainup_v2.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.util.Optional;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
public class UserRepositoryTest extends BaseContainerTest {

    @Autowired
    UserRepository userRepository;

    @Test
    void existsByEmail_returnsTrue_WhenEmailExists(){
//        userRepository.save(new User("test", "test@test.com", "pass", Role.USER));
        userRepository.save(User.builder().displayName("test").email("test@test.com").password("pass").build());

        assertTrue(userRepository.existsByEmail("test@test.com"));
    }

    @Test
    void findByEmail_returnsEntity_WhenEmailExists(){
        userRepository.save(User.builder().displayName("test").email("test@test.com").password("pass").build());

        Optional<User> found = userRepository.findByEmail("test@test.com");

        assertThat(found).isPresent();
        assertEquals("test",found.get().getDisplayName());
        assertEquals("test@test.com",found.get().getEmail());
    }

    @Test
    void findWithRoutines_ById_returnsEntity_WhenEmailExists(){
        User user = userRepository.save(User.builder().displayName("test").email("test@test.com").password("pass").build());

        Optional<User> found = userRepository.findWithRoutinesById(user.getId());

        assertThat(found).isPresent();
        assertThat(found.get().getFollowedRoutines()).isEmpty();
    }


}
