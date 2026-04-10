package com.example.intelligentexaminationsystem.question.service;

import com.example.intelligentexaminationsystem.domain.question.KnowledgePoint;
import com.example.intelligentexaminationsystem.question.dto.CreateKnowledgePointRequest;
import com.example.intelligentexaminationsystem.repository.question.KnowledgePointRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class KnowledgePointService {

    private final KnowledgePointRepository knowledgePointRepository;

    public KnowledgePointService(KnowledgePointRepository knowledgePointRepository) {
        this.knowledgePointRepository = knowledgePointRepository;
    }

    public KnowledgePoint create(CreateKnowledgePointRequest request) {
        KnowledgePoint knowledgePoint = KnowledgePoint.create(
                request.courseId(),
                request.parentId(),
                request.code(),
                request.name(),
                request.level());
        return knowledgePointRepository.save(knowledgePoint);
    }

    public List<KnowledgePoint> listByCourse(Long courseId) {
        return knowledgePointRepository.findByCourseId(courseId);
    }

}
