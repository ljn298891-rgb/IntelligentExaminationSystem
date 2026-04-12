package com.example.intelligentexaminationsystem.exam.service;

import org.junit.jupiter.api.Test;
import org.springframework.data.redis.core.HashOperations;
import org.springframework.data.redis.core.StringRedisTemplate;

import java.time.LocalDateTime;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ExamRuntimeStateServiceTest {

    @Test
    void shouldWriteMinimalRuntimeStateToRedis() {
        StringRedisTemplate stringRedisTemplate = mock(StringRedisTemplate.class);
        @SuppressWarnings("unchecked")
        HashOperations<String, Object, Object> hashOperations = mock(HashOperations.class);
        when(stringRedisTemplate.opsForHash()).thenReturn(hashOperations);

        ExamRuntimeStateService examRuntimeStateService = new ExamRuntimeStateService(stringRedisTemplate);
        LocalDateTime startedAt = LocalDateTime.parse("2026-04-20T09:00:00");
        LocalDateTime expectedEndAt = LocalDateTime.parse("2026-04-20T11:00:00");

        examRuntimeStateService.saveSessionState(301L, "IN_PROGRESS", startedAt, expectedEndAt, false);

        @SuppressWarnings("unchecked")
        Map<Object, Object> expected = Map.of(
                "status", "IN_PROGRESS",
                "startedAt", startedAt.toString(),
                "expectedEndAt", expectedEndAt.toString(),
                "submitLocked", "false"
        );
        verify(hashOperations).putAll("exam:session:301", expected);
        assertThat(examRuntimeStateService.redisKey(301L)).isEqualTo("exam:session:301");
    }
}
