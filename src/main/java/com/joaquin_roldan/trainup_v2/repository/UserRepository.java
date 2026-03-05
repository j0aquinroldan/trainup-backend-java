package com.joaquin_roldan.trainup_v2.repository;

import com.joaquin_roldan.trainup_v2.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User,Long>{
    boolean existsByEmail(String email);

    Optional<User> findByEmail(String email);


    @Query("""
        SELECT u FROM User u
        LEFT JOIN FETCH u.followedRoutines rt
        LEFT JOIN FETCH rt.routine
        WHERE u.id=:id
""")
    Optional<User> findByIdWithRoutines(@Param("id") Long id);
}
