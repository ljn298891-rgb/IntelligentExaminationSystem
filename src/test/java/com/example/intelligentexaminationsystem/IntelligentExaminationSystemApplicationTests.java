package com.example.intelligentexaminationsystem;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.boot.test.context.ConfigDataApplicationContextInitializer;

import static org.assertj.core.api.Assertions.assertThat;

class IntelligentExaminationSystemApplicationTests {

    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withInitializer(new ConfigDataApplicationContextInitializer());

    @Test
    void shouldLoadApplicationNameFromYaml() {
        contextRunner.run(context ->
                assertThat(context.getEnvironment().getProperty("spring.application.name"))
                        .isEqualTo("IntelligentExaminationSystem"));
    }

}
