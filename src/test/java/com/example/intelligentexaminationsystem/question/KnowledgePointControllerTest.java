package com.example.intelligentexaminationsystem.question;

import com.example.intelligentexaminationsystem.domain.question.KnowledgePoint;
import com.example.intelligentexaminationsystem.question.controller.KnowledgePointController;
import com.example.intelligentexaminationsystem.question.dto.CreateKnowledgePointRequest;
import com.example.intelligentexaminationsystem.question.service.KnowledgePointService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.lang.reflect.Constructor;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(KnowledgePointController.class)
@Import(KnowledgePointControllerTest.TestSecurityConfig.class)
class KnowledgePointControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private KnowledgePointService knowledgePointService;

    @Test
    void shouldCreateKnowledgePointSuccessfully() throws Exception {
        KnowledgePoint knowledgePoint = newEntity();
        knowledgePoint.setId(42L);
        knowledgePoint.setCourseId(7L);
        knowledgePoint.setParentId(3L);
        knowledgePoint.setCode("KP-001");
        knowledgePoint.setName("Binary Search");
        knowledgePoint.setLevel(2);

        when(knowledgePointService.create(any(CreateKnowledgePointRequest.class))).thenReturn(knowledgePoint);

        mockMvc.perform(post("/api/question/knowledge-points")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"courseId":7,"parentId":3,"code":"KP-001","name":"Binary Search","level":2}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(42))
                .andExpect(jsonPath("$.data.courseId").value(7))
                .andExpect(jsonPath("$.data.parentId").value(3))
                .andExpect(jsonPath("$.data.code").value("KP-001"))
                .andExpect(jsonPath("$.data.name").value("Binary Search"))
                .andExpect(jsonPath("$.data.level").value(2));
    }

    private static KnowledgePoint newEntity() {
        try {
            Constructor<KnowledgePoint> constructor = KnowledgePoint.class.getDeclaredConstructor();
            constructor.setAccessible(true);
            return constructor.newInstance();
        } catch (ReflectiveOperationException exception) {
            throw new IllegalStateException("Failed to instantiate KnowledgePoint", exception);
        }
    }

    @TestConfiguration
    @EnableWebSecurity
    static class TestSecurityConfig {

        @Bean
        SecurityFilterChain testSecurityFilterChain(HttpSecurity http) throws Exception {
            return http.csrf(AbstractHttpConfigurer::disable)
                    .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                    .authorizeHttpRequests(registry -> registry.anyRequest().permitAll())
                    .build();
        }
    }
}
