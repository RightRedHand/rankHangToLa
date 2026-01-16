CREATE DATABASE IF NOT EXISTS rank_tool DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE rank_tool;

CREATE TABLE IF NOT EXISTS rank_project (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    description TEXT,
    create_time DATETIME NOT NULL,
    update_time DATETIME NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS image (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    file_name VARCHAR(255) NOT NULL,
    file_path VARCHAR(512) NOT NULL,
    file_url VARCHAR(512) NOT NULL,
    project_id BIGINT NOT NULL,
    rank_level INT DEFAULT NULL,
    position INT DEFAULT NULL,
    row_position INT DEFAULT NULL,
    is_in_rank BOOLEAN DEFAULT FALSE,
    FOREIGN KEY (project_id) REFERENCES rank_project(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;