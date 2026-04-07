CREATE DATABASE IF NOT EXISTS resume_screening;
USE resume_screening;

CREATE TABLE IF NOT EXISTS analysis_results (
    id INT AUTO_INCREMENT PRIMARY KEY,
    score INT NOT NULL,
    keyword_coverage INT NOT NULL,
    fit_level VARCHAR(20) NOT NULL,
    missing_skills TEXT,
    matched_skills TEXT,
    recommendations TEXT,
    summary TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
