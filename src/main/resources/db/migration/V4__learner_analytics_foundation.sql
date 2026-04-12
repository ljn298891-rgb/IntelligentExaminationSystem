CREATE TABLE `learner_profile` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `student_id` BIGINT NOT NULL,
    `total_exam_count` INT NOT NULL DEFAULT 0,
    `avg_score` DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    `latest_score` DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    `overall_mastery` DECIMAL(5, 2) NOT NULL DEFAULT 0.00,
    `weak_knowledge_count` INT NOT NULL DEFAULT 0,
    `last_analyzed_at` DATETIME(6) NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_learner_profile_student_id` (`student_id`),
    CONSTRAINT `fk_learner_profile_student` FOREIGN KEY (`student_id`) REFERENCES `user` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `learner_knowledge_mastery` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `student_id` BIGINT NOT NULL,
    `knowledge_id` BIGINT NOT NULL,
    `mastery_score` DECIMAL(5, 2) NOT NULL DEFAULT 0.00,
    `attempt_count` INT NOT NULL DEFAULT 0,
    `last_session_id` BIGINT NOT NULL,
    `weighted_score` DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    `weighted_total` DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    `is_weak` BOOLEAN NOT NULL DEFAULT FALSE,
    `last_analyzed_at` DATETIME(6) NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_learner_knowledge_mastery_student_knowledge` (`student_id`, `knowledge_id`),
    KEY `idx_learner_knowledge_mastery_student_id` (`student_id`),
    KEY `idx_learner_knowledge_mastery_knowledge_id` (`knowledge_id`),
    KEY `idx_learner_knowledge_mastery_last_session_id` (`last_session_id`),
    CONSTRAINT `fk_learner_knowledge_mastery_student` FOREIGN KEY (`student_id`) REFERENCES `user` (`id`),
    CONSTRAINT `fk_learner_knowledge_mastery_knowledge_point` FOREIGN KEY (`knowledge_id`) REFERENCES `knowledge_point` (`id`),
    CONSTRAINT `fk_learner_knowledge_mastery_last_session` FOREIGN KEY (`last_session_id`) REFERENCES `exam_session` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `learner_analysis_snapshot` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `session_id` BIGINT NOT NULL,
    `student_id` BIGINT NOT NULL,
    `exam_record_id` BIGINT NOT NULL,
    `total_score` DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    `overall_mastery` DECIMAL(5, 2) NOT NULL DEFAULT 0.00,
    `weak_knowledge_count` INT NOT NULL DEFAULT 0,
    `generated_at` DATETIME(6) NOT NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_learner_analysis_snapshot_session_id` (`session_id`),
    KEY `idx_learner_analysis_snapshot_student_id` (`student_id`),
    KEY `idx_learner_analysis_snapshot_exam_record_id` (`exam_record_id`),
    CONSTRAINT `fk_learner_analysis_snapshot_session` FOREIGN KEY (`session_id`) REFERENCES `exam_session` (`id`),
    CONSTRAINT `fk_learner_analysis_snapshot_student` FOREIGN KEY (`student_id`) REFERENCES `user` (`id`),
    CONSTRAINT `fk_learner_analysis_snapshot_exam_record` FOREIGN KEY (`exam_record_id`) REFERENCES `exam_record` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `learner_recommendation` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `snapshot_id` BIGINT NOT NULL,
    `student_id` BIGINT NOT NULL,
    `knowledge_id` BIGINT NOT NULL,
    `question_ids_json` LONGTEXT NOT NULL,
    `recommendation_type` VARCHAR(64) NOT NULL,
    `reason_text` LONGTEXT NOT NULL,
    `status` VARCHAR(32) NOT NULL,
    `strategy_code` VARCHAR(64) NOT NULL,
    `strategy_version` VARCHAR(32) NOT NULL,
    `target_mastery_band` VARCHAR(32) NOT NULL,
    `difficulty_policy` VARCHAR(64) NOT NULL,
    `created_at` DATETIME(6) NOT NULL,
    PRIMARY KEY (`id`),
    KEY `idx_learner_recommendation_snapshot_id` (`snapshot_id`),
    KEY `idx_learner_recommendation_student_id` (`student_id`),
    KEY `idx_learner_recommendation_knowledge_id` (`knowledge_id`),
    CONSTRAINT `fk_learner_recommendation_snapshot` FOREIGN KEY (`snapshot_id`) REFERENCES `learner_analysis_snapshot` (`id`),
    CONSTRAINT `fk_learner_recommendation_student` FOREIGN KEY (`student_id`) REFERENCES `user` (`id`),
    CONSTRAINT `fk_learner_recommendation_knowledge_point` FOREIGN KEY (`knowledge_id`) REFERENCES `knowledge_point` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
