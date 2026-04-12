package com.example.intelligentexaminationsystem.exam.service;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service
public class ExamRuntimeStateService {

    private static final String SESSION_ID_KEY = "sessionId";
    private static final String STATUS_KEY = "status";
    private static final String STARTED_AT_KEY = "startedAt";
    private static final String EXPECTED_END_AT_KEY = "expectedEndAt";
    private static final String SUBMIT_LOCKED_KEY = "submitLocked";

    private final StringRedisTemplate stringRedisTemplate;

    public ExamRuntimeStateService(StringRedisTemplate stringRedisTemplate) {
        this.stringRedisTemplate = stringRedisTemplate;
    }

    public void saveSessionState(Long sessionId,
                                 String status,
                                 LocalDateTime startedAt,
                                 LocalDateTime expectedEndAt,
                                 boolean submitLocked) {
        stringRedisTemplate.opsForHash().put(redisKey(sessionId), SESSION_ID_KEY, String.valueOf(sessionId));

        Map<String, String> runtimeState = new HashMap<>();
        runtimeState.put(STATUS_KEY, status);
        runtimeState.put(STARTED_AT_KEY, format(startedAt));
        runtimeState.put(EXPECTED_END_AT_KEY, format(expectedEndAt));
        runtimeState.put(SUBMIT_LOCKED_KEY, Boolean.toString(submitLocked));
        stringRedisTemplate.opsForHash().putAll(redisKey(sessionId), runtimeState);
    }

    public void save(Long sessionId,
                     String status,
                     LocalDateTime startedAt,
                     LocalDateTime expectedEndAt,
                     boolean submitLocked) {
        saveSessionState(sessionId, status, startedAt, expectedEndAt, submitLocked);
    }

    String redisKey(Long sessionId) {
        return "exam:session:" + sessionId;
    }

    private String format(LocalDateTime dateTime) {
        return dateTime == null ? null : dateTime.toString();
    }
}
