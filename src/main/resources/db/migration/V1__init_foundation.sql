CREATE TABLE IF NOT EXISTS `role` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `code` VARCHAR(64) NOT NULL,
    `name` VARCHAR(128) NOT NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_role_code` (`code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS `user` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `username` VARCHAR(64) NOT NULL,
    `password_hash` VARCHAR(255) NOT NULL,
    `real_name` VARCHAR(128) NOT NULL,
    `role_type` VARCHAR(64) NOT NULL,
    `status` VARCHAR(32) NOT NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_username` (`username`),
    CONSTRAINT `fk_user_role_type` FOREIGN KEY (`role_type`) REFERENCES `role` (`code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS `course` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `name` VARCHAR(128) NOT NULL,
    `teacher_id` BIGINT NOT NULL,
    PRIMARY KEY (`id`),
    KEY `idx_course_teacher_id` (`teacher_id`),
    CONSTRAINT `fk_course_teacher` FOREIGN KEY (`teacher_id`) REFERENCES `user` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS `knowledge_point` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `course_id` BIGINT NOT NULL,
    `parent_id` BIGINT NULL,
    `code` VARCHAR(64) NOT NULL,
    `name` VARCHAR(128) NOT NULL,
    `level` INT NOT NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_knowledge_point_course_code` (`course_id`, `code`),
    KEY `idx_knowledge_point_course_id` (`course_id`),
    KEY `idx_knowledge_point_parent_id` (`parent_id`),
    CONSTRAINT `fk_knowledge_point_course` FOREIGN KEY (`course_id`) REFERENCES `course` (`id`),
    CONSTRAINT `fk_knowledge_point_parent` FOREIGN KEY (`parent_id`) REFERENCES `knowledge_point` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS `question` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `course_id` BIGINT NOT NULL,
    `type` VARCHAR(32) NOT NULL,
    `stem` LONGTEXT NOT NULL,
    `difficulty` VARCHAR(32) NOT NULL,
    `score` DECIMAL(10, 2) NOT NULL,
    `discrimination` DECIMAL(5, 2) NULL,
    `status` VARCHAR(32) NOT NULL,
    `exposure_count` INT NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    KEY `idx_question_course_id` (`course_id`),
    CONSTRAINT `fk_question_course` FOREIGN KEY (`course_id`) REFERENCES `course` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS `question_option` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `question_id` BIGINT NOT NULL,
    `option_label` VARCHAR(16) NOT NULL,
    `option_content` LONGTEXT NOT NULL,
    `is_correct` BOOLEAN NOT NULL DEFAULT FALSE,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_question_option_question_label` (`question_id`, `option_label`),
    KEY `idx_question_option_question_id` (`question_id`),
    CONSTRAINT `fk_question_option_question` FOREIGN KEY (`question_id`) REFERENCES `question` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS `question_knowledge` (
    `question_id` BIGINT NOT NULL,
    `knowledge_id` BIGINT NOT NULL,
    `weight` DECIMAL(5, 2) NOT NULL,
    PRIMARY KEY (`question_id`, `knowledge_id`),
    KEY `idx_question_knowledge_knowledge_id` (`knowledge_id`),
    CONSTRAINT `fk_question_knowledge_question` FOREIGN KEY (`question_id`) REFERENCES `question` (`id`),
    CONSTRAINT `fk_question_knowledge_knowledge_point` FOREIGN KEY (`knowledge_id`) REFERENCES `knowledge_point` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
