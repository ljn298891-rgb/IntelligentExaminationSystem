package com.example.intelligentexaminationsystem.question;

import com.example.intelligentexaminationsystem.domain.question.Question;
import com.example.intelligentexaminationsystem.question.controller.QuestionController;
import com.example.intelligentexaminationsystem.question.dto.CreateQuestionRequest;
import com.example.intelligentexaminationsystem.question.service.QuestionService;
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

import java.math.BigDecimal;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(QuestionController.class)
@Import(QuestionControllerTest.TestSecurityConfig.class)
class QuestionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private QuestionService questionService;

    @Test
    void shouldCreateQuestionSuccessfully() throws Exception {
        Question question = Question.create(
                7L,
                "single_choice",
                "What is 1 + 1?",
                "0.80",
                "ACTIVE",
                new BigDecimal("5.00"),
                new BigDecimal("0.20")
        );
        question.setId(99L);
        when(questionService.create(argThat(request ->
                request.courseId().equals(7L)
                        && request.type().equals("single_choice")
                        && request.stem().equals("What is 1 + 1?")
                        && request.difficulty().compareTo(new BigDecimal("0.80")) == 0
                        && request.score().compareTo(new BigDecimal("5.00")) == 0
                        && request.discrimination().compareTo(new BigDecimal("0.20")) == 0
                        && request.status().equals("ACTIVE")
                        && request.knowledgeIds().equals(java.util.List.of(11L, 12L))
                        && request.options().equals(java.util.List.of(
                        new CreateQuestionRequest.QuestionOptionRequest("A", "1", false),
                        new CreateQuestionRequest.QuestionOptionRequest("B", "2", true),
                        new CreateQuestionRequest.QuestionOptionRequest("C", "3", false),
                        new CreateQuestionRequest.QuestionOptionRequest("D", "4", false))))))
                .thenReturn(question);

        mockMvc.perform(post("/api/questions")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                                {"courseId":7,"type":"single_choice","stem":"What is 1 + 1?","difficulty":0.80,"score":5.00,"discrimination":0.20,"status":"ACTIVE","knowledgeIds":[11,12],"options":[{"label":"A","content":"1","isCorrect":false},{"label":"B","content":"2","isCorrect":true},{"label":"C","content":"3","isCorrect":false},{"label":"D","content":"4","isCorrect":false}]}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(99))
                .andExpect(jsonPath("$.data.courseId").value(7))
                .andExpect(jsonPath("$.data.type").value("single_choice"))
                .andExpect(jsonPath("$.data.stem").value("What is 1 + 1?"))
                .andExpect(jsonPath("$.data.difficulty").value("0.80"))
                .andExpect(jsonPath("$.data.status").value("ACTIVE"))
                .andExpect(jsonPath("$.data.score").value(5.00))
                .andExpect(jsonPath("$.data.discrimination").value(0.20));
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
