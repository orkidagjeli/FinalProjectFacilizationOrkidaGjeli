package com.facilization.conference_demo.repository;

import com.facilization.conference_demo.model.Users;
import com.facilization.conference_demo.repositories.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class UserRepositoryTest {

    @Autowired
    private UserRepository userRepository;

    @Test
    void shouldFindUserByEmail() {

        Users user = new Users();
        user.setUsername("john");
        user.setEmail("john@test.com");
        user.setPassword("password");

        userRepository.save(user);

        Optional<Users> foundUser = userRepository.findByEmail("john@test.com");

        assertThat(foundUser).isPresent();
        assertThat(foundUser.get().getUsername()).isEqualTo("john");
    }
}