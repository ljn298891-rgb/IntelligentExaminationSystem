package com.example.intelligentexaminationsystem;

import com.example.intelligentexaminationsystem.domain.course.Course;
import com.example.intelligentexaminationsystem.domain.question.Question;
import com.example.intelligentexaminationsystem.domain.question.QuestionOption;
import com.example.intelligentexaminationsystem.domain.user.Role;
import com.example.intelligentexaminationsystem.domain.user.User;
import com.example.intelligentexaminationsystem.repository.course.CourseRepository;
import com.example.intelligentexaminationsystem.repository.question.QuestionRepository;
import com.example.intelligentexaminationsystem.repository.user.RoleRepository;
import com.example.intelligentexaminationsystem.repository.user.UserRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.lang.reflect.Constructor;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class QuestionDefaultValuePersistenceTest {

    private static final String TEST_SCHEMA = "intelligent_exam_system_defaults_smoke";

    static {
        TestMySqlSchema.recreateAndMigrate(TEST_SCHEMA);
    }

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private QuestionRepository questionRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @PersistenceContext
    private EntityManager entityManager;

    @Test
    @Transactional
    void shouldPersistDefaultedQuestionFieldsWithoutNullWrites() {
        Role role = newEntity(Role.class);
        role.setCode("teacher");
        role.setName("Teacher");
        roleRepository.saveAndFlush(role);

        User user = newEntity(User.class);
        user.setUsername("teacher1");
        user.setPasswordHash("hash");
        user.setRealName("Teacher One");
        user.setRoleType("teacher");
        user.setStatus("ACTIVE");
        userRepository.saveAndFlush(user);

        Course course = newEntity(Course.class);
        course.setName("Algorithms");
        course.setTeacherId(user.getId());
        courseRepository.saveAndFlush(course);

        Question question = newEntity(Question.class);
        question.setCourseId(course.getId());
        question.setType("single_choice");
        question.setStem("What is 1 + 1?");
        question.setDifficulty("EASY");
        question.setScore(new BigDecimal("5.00"));
        question.setDiscrimination(new BigDecimal("0.20"));
        question.setStatus("ACTIVE");
        question.setExposureCount(null);
        questionRepository.saveAndFlush(question);

        QuestionOption option = newEntity(QuestionOption.class);
        option.setQuestionId(question.getId());
        option.setOptionLabel("A");
        option.setOptionContent("2");
        option.setCorrect(null);
        entityManager.persist(option);
        entityManager.flush();

        Integer exposureCount = jdbcTemplate.queryForObject(
                "SELECT exposure_count FROM question WHERE id = ?",
                Integer.class,
                question.getId());
        Boolean isCorrect = jdbcTemplate.queryForObject(
                "SELECT is_correct FROM question_option WHERE id = ?",
                Boolean.class,
                option.getId());

        assertThat(exposureCount).isEqualTo(0);
        assertThat(isCorrect).isFalse();
    }

    private static <T> T newEntity(Class<T> type) {
        try {
            Constructor<T> constructor = type.getDeclaredConstructor();
            constructor.setAccessible(true);
            return constructor.newInstance();
        } catch (ReflectiveOperationException exception) {
            throw new IllegalStateException("Failed to instantiate " + type.getSimpleName(), exception);
        }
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
