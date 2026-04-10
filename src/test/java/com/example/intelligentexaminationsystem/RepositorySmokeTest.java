package com.example.intelligentexaminationsystem;

import com.example.intelligentexaminationsystem.repository.user.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class RepositorySmokeTest {

    private static final String TEST_SCHEMA = "intelligent_exam_system_repository_smoke";

    static {
        TestMySqlSchema.recreateAndMigrate(TEST_SCHEMA);
    }

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ApplicationContext applicationContext;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void shouldCreateRepositoryBeans() {
        assertThat(userRepository).isNotNull();
        assertThat(applicationContext.containsBean("paperTemplateRepository")).isTrue();
        assertThat(applicationContext.containsBean("paperTemplateRuleRepository")).isTrue();
        assertThat(applicationContext.containsBean("generatedPaperRepository")).isTrue();
        assertThat(applicationContext.containsBean("generatedPaperQuestionRepository")).isTrue();
        assertThat(applicationContext.containsBean("paperGenerationLogRepository")).isTrue();
        assertThat(applicationContext.containsBean("examRepository")).isTrue();
        assertThat(applicationContext.containsBean("examSessionRepository")).isTrue();
        assertThat(applicationContext.containsBean("examAnswerRepository")).isTrue();
        assertThat(applicationContext.containsBean("examRecordRepository")).isTrue();
        assertThat(applicationContext.containsBean("learnerProfileRepository")).isTrue();
        assertThat(applicationContext.containsBean("learnerKnowledgeMasteryRepository")).isTrue();
        assertThat(applicationContext.containsBean("learnerAnalysisSnapshotRepository")).isTrue();
        assertThat(applicationContext.containsBean("learnerRecommendationRepository")).isTrue();
    }

    @Test
    void shouldCreatePaperGenerationTables() {
        assertThat(jdbcTemplate.queryForObject("show tables like 'paper_template'", String.class)).isEqualTo("paper_template");
        assertThat(jdbcTemplate.queryForObject("show tables like 'paper_template_rule'", String.class)).isEqualTo("paper_template_rule");
        assertThat(jdbcTemplate.queryForObject("show tables like 'generated_paper'", String.class)).isEqualTo("generated_paper");
        assertThat(jdbcTemplate.queryForObject("show tables like 'generated_paper_question'", String.class)).isEqualTo("generated_paper_question");
        assertThat(jdbcTemplate.queryForObject("show tables like 'paper_generation_log'", String.class)).isEqualTo("paper_generation_log");
        assertThat(jdbcTemplate.queryForObject("show tables like 'exam'", String.class)).isEqualTo("exam");
        assertThat(jdbcTemplate.queryForObject("show tables like 'exam_session'", String.class)).isEqualTo("exam_session");
        assertThat(jdbcTemplate.queryForObject("show tables like 'exam_answer'", String.class)).isEqualTo("exam_answer");
        assertThat(jdbcTemplate.queryForObject("show tables like 'exam_record'", String.class)).isEqualTo("exam_record");
        assertThat(jdbcTemplate.queryForObject("show tables like 'learner_profile'", String.class)).isEqualTo("learner_profile");
        assertThat(jdbcTemplate.queryForObject("show tables like 'learner_knowledge_mastery'", String.class)).isEqualTo("learner_knowledge_mastery");
        assertThat(jdbcTemplate.queryForObject("show tables like 'learner_analysis_snapshot'", String.class)).isEqualTo("learner_analysis_snapshot");
        assertThat(jdbcTemplate.queryForObject("show tables like 'learner_recommendation'", String.class)).isEqualTo("learner_recommendation");
    }

    @DynamicPropertySource
    static void registerDatasource(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", () -> "jdbc:mysql://localhost:3306/" + TEST_SCHEMA + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Singapore&characterEncoding=UTF-8");
        registry.add("spring.datasource.username", () -> "root");
        registry.add("spring.datasource.password", () -> "root_password");
    }

    @org.junit.jupiter.api.AfterAll
    static void dropSchema() {
        TestMySqlSchema.dropSchema(TEST_SCHEMA);
    }
}
