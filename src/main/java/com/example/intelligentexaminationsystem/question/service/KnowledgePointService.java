package com.example.intelligentexaminationsystem.question.service;

import com.example.intelligentexaminationsystem.domain.question.KnowledgePoint;
import com.example.intelligentexaminationsystem.question.dto.CreateKnowledgePointRequest;
import com.example.intelligentexaminationsystem.repository.question.KnowledgePointRepository;
import org.springframework.stereotype.Service;

import java.lang.reflect.Constructor;
import java.util.List;

@Service
public class KnowledgePointService {

    private final KnowledgePointRepository knowledgePointRepository;

    public KnowledgePointService(KnowledgePointRepository knowledgePointRepository) {
        this.knowledgePointRepository = knowledgePointRepository;
    }

    public KnowledgePoint create(CreateKnowledgePointRequest request) {
        KnowledgePoint knowledgePoint = newEntity();
        knowledgePoint.setCourseId(request.courseId());
        knowledgePoint.setParentId(request.parentId());
        knowledgePoint.setCode(request.code());
        knowledgePoint.setName(request.name());
        knowledgePoint.setLevel(request.level());
        return knowledgePointRepository.save(knowledgePoint);
    }

    public List<KnowledgePoint> listByCourse(Long courseId) {
        return knowledgePointRepository.findByCourseId(courseId);
    }

    private KnowledgePoint newEntity() {
        try {
            Constructor<KnowledgePoint> constructor = KnowledgePoint.class.getDeclaredConstructor();
            constructor.setAccessible(true);
            return constructor.newInstance();
        } catch (ReflectiveOperationException exception) {
            throw new IllegalStateException("Failed to instantiate KnowledgePoint", exception);
        }
    }
}
