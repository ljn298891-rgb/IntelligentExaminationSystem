CREATE TABLE `paper_template` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `name` VARCHAR(128) NOT NULL,
    `course_id` BIGINT NOT NULL,
    `target_difficulty` DECIMAL(5, 2) NOT NULL,
    `total_score` DECIMAL(10, 2) NOT NULL,
    `duration_minutes` INT NOT NULL,
    `status` VARCHAR(32) NOT NULL,
    PRIMARY KEY (`id`),
    KEY `idx_paper_template_course_id` (`course_id`),
    CONSTRAINT `fk_paper_template_course` FOREIGN KEY (`course_id`) REFERENCES `course` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `paper_template_rule` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `template_id` BIGINT NOT NULL,
    `question_type` VARCHAR(32) NOT NULL,
    `question_count` INT NOT NULL,
    `score_per_question` DECIMAL(10, 2) NOT NULL,
    `required_knowledge_ids` LONGTEXT NOT NULL,
    PRIMARY KEY (`id`),
    KEY `idx_paper_template_rule_template_id` (`template_id`),
    CONSTRAINT `fk_paper_template_rule_template` FOREIGN KEY (`template_id`) REFERENCES `paper_template` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `generated_paper` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `template_id` BIGINT NOT NULL,
    `generated_by` VARCHAR(128) NULL,
    `total_score` DECIMAL(10, 2) NOT NULL,
    `fitness_score` DECIMAL(10, 4) NULL,
    `generation_count` INT NOT NULL,
    `question_count` INT NOT NULL,
    `duration_minutes` INT NOT NULL,
    `status` VARCHAR(32) NOT NULL,
    PRIMARY KEY (`id`),
    KEY `idx_generated_paper_template_id` (`template_id`),
    CONSTRAINT `fk_generated_paper_template` FOREIGN KEY (`template_id`) REFERENCES `paper_template` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `generated_paper_question` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `generated_paper_id` BIGINT NOT NULL,
    `question_id` BIGINT NOT NULL,
    `display_order` INT NOT NULL,
    `score` DECIMAL(10, 2) NOT NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_generated_paper_question_unique_question` (`generated_paper_id`, `question_id`),
    UNIQUE KEY `uk_generated_paper_question_order` (`generated_paper_id`, `display_order`),
    KEY `idx_generated_paper_question_generated_paper_id` (`generated_paper_id`),
    KEY `idx_generated_paper_question_question_id` (`question_id`),
    CONSTRAINT `fk_generated_paper_question_generated_paper` FOREIGN KEY (`generated_paper_id`) REFERENCES `generated_paper` (`id`),
    CONSTRAINT `fk_generated_paper_question_question` FOREIGN KEY (`question_id`) REFERENCES `question` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `paper_generation_log` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `template_id` BIGINT NOT NULL,
    `generated_paper_id` BIGINT NULL,
    `generator` VARCHAR(128) NOT NULL,
    `status` VARCHAR(32) NOT NULL,
    `message` LONGTEXT NULL,
    PRIMARY KEY (`id`),
    KEY `idx_paper_generation_log_template_id` (`template_id`),
    KEY `idx_paper_generation_log_generated_paper_id` (`generated_paper_id`),
    CONSTRAINT `fk_paper_generation_log_template` FOREIGN KEY (`template_id`) REFERENCES `paper_template` (`id`),
    CONSTRAINT `fk_paper_generation_log_generated_paper` FOREIGN KEY (`generated_paper_id`) REFERENCES `generated_paper` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
