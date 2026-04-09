package com.example.intelligentexaminationsystem;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.env.Environment;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class IntelligentExaminationSystemApplicationTests {

    @Autowired
    private Environment environment;

    @Test
    void shouldLoadApplicationNameFromYaml() {
        assertThat(environment.getProperty("spring.application.name"))
                .isEqualTo("IntelligentExaminationSystem");
    }

}
