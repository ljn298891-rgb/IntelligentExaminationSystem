package com.example.intelligentexaminationsystem.domain.paper;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "paper_generation_log")
public class PaperGenerationLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "template_id", nullable = false)
    private Long templateId;

    @Column(name = "generated_paper_id")
    private Long generatedPaperId;

    @Column(nullable = false, length = 128)
    private String generator;

    @Column(nullable = false, length = 32)
    private String status;

    @Column(columnDefinition = "longtext")
    private String message;

    protected PaperGenerationLog() {
    }

    public static PaperGenerationLog create(Long templateId,
                                            Long generatedPaperId,
                                            String generator,
                                            String status,
                                            String message) {
        PaperGenerationLog paperGenerationLog = new PaperGenerationLog();
        paperGenerationLog.setTemplateId(templateId);
        paperGenerationLog.setGeneratedPaperId(generatedPaperId);
        paperGenerationLog.setGenerator(generator);
        paperGenerationLog.setStatus(status);
        paperGenerationLog.setMessage(message);
        return paperGenerationLog;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getTemplateId() {
        return templateId;
    }

    public void setTemplateId(Long templateId) {
        this.templateId = templateId;
    }

    public Long getGeneratedPaperId() {
        return generatedPaperId;
    }

    public void setGeneratedPaperId(Long generatedPaperId) {
        this.generatedPaperId = generatedPaperId;
    }

    public String getGenerator() {
        return generator;
    }

    public void setGenerator(String generator) {
        this.generator = generator;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
