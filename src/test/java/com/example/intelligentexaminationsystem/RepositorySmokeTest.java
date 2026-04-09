package com.example.intelligentexaminationsystem;

import com.example.intelligentexaminationsystem.repository.user.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class RepositorySmokeTest {

    @Autowired
    private UserRepository userRepository;

    @Test
    void shouldCreateRepositoryBeans() {
        assertThat(userRepository).isNotNull();
    }
}
