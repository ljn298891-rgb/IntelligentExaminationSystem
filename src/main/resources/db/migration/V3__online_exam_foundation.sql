CREATE TABLE `exam` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `generated_paper_id` BIGINT NOT NULL,
    `name` VARCHAR(128) NOT NULL,
    `status` VARCHAR(32) NOT NULL,
    `start_time` DATETIME(6) NULL,
    `end_time` DATETIME(6) NULL,
    `scoring_strategy` VARCHAR(32) NOT NULL,
    PRIMARY KEY (`id`),
    KEY `idx_exam_generated_paper_id` (`generated_paper_id`),
    CONSTRAINT `fk_exam_generated_paper` FOREIGN KEY (`generated_paper_id`) REFERENCES `generated_paper` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `exam_session` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `exam_id` BIGINT NOT NULL,
    `student_id` BIGINT NOT NULL,
    `status` VARCHAR(32) NOT NULL,
    `started_at` DATETIME(6) NULL,
    `submitted_at` DATETIME(6) NULL,
    `remaining_seconds` INT NOT NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_exam_session_exam_student` (`exam_id`, `student_id`),
    KEY `idx_exam_session_exam_id` (`exam_id`),
    KEY `idx_exam_session_student_id` (`student_id`),
    CONSTRAINT `fk_exam_session_exam` FOREIGN KEY (`exam_id`) REFERENCES `exam` (`id`),
    CONSTRAINT `fk_exam_session_student` FOREIGN KEY (`student_id`) REFERENCES `user` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `exam_answer` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `session_id` BIGINT NOT NULL,
    `question_id` BIGINT NOT NULL,
    `answer_content` LONGTEXT NOT NULL,
    `is_correct` BOOLEAN NULL,
    `answered_at` DATETIME(6) NOT NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_exam_answer_session_question` (`session_id`, `question_id`),
    KEY `idx_exam_answer_session_id` (`session_id`),
    KEY `idx_exam_answer_question_id` (`question_id`),
    CONSTRAINT `fk_exam_answer_session` FOREIGN KEY (`session_id`) REFERENCES `exam_session` (`id`),
    CONSTRAINT `fk_exam_answer_question` FOREIGN KEY (`question_id`) REFERENCES `question` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `exam_record` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `session_id` BIGINT NOT NULL,
    `total_score` DECIMAL(10, 2) NOT NULL,
    `objective_score` DECIMAL(10, 2) NOT NULL,
    `subjective_score` DECIMAL(10, 2) NOT NULL,
    `submitted_at` DATETIME(6) NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_exam_record_session_id` (`session_id`),
    KEY `idx_exam_record_session_id` (`session_id`),
    CONSTRAINT `fk_exam_record_session` FOREIGN KEY (`session_id`) REFERENCES `exam_session` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
