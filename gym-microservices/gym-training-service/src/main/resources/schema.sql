-- 训练计划表
CREATE TABLE IF NOT EXISTS training_plan (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    plan_name VARCHAR(255) NOT NULL,
    plan_description TEXT,
    user_id BIGINT NOT NULL,
    week_count INT NOT NULL,
    status VARCHAR(20) DEFAULT 'ACTIVE',
    create_time DATETIME NOT NULL,
    update_time DATETIME NOT NULL,
    FOREIGN KEY (user_id) REFERENCES user(id)
);

-- 训练计划详情表
CREATE TABLE IF NOT EXISTS training_plan_detail (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    plan_id BIGINT NOT NULL,
    day_of_week INT NOT NULL,
    exercise_content TEXT NOT NULL,
    duration INT NOT NULL,
    create_time DATETIME NOT NULL,
    update_time DATETIME NOT NULL,
    FOREIGN KEY (plan_id) REFERENCES training_plan(id)
);

-- 训练记录表
CREATE TABLE IF NOT EXISTS training_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    plan_id BIGINT,
    record_date DATE NOT NULL,
    exercise_name VARCHAR(255) NOT NULL,
    sets INT NOT NULL,
    reps INT NOT NULL,
    duration INT NOT NULL,
    notes TEXT,
    create_time DATETIME NOT NULL,
    update_time DATETIME NOT NULL,
    FOREIGN KEY (user_id) REFERENCES user(id),
    FOREIGN KEY (plan_id) REFERENCES training_plan(id)
);

-- 训练分析表
CREATE TABLE IF NOT EXISTS training_analysis (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    analysis_date DATE NOT NULL,
    total_workout_time INT NOT NULL,
    total_calories_burned INT NOT NULL,
    avg_workout_duration INT NOT NULL,
    workout_frequency INT NOT NULL,
    analysis_result TEXT NOT NULL,
    create_time DATETIME NOT NULL,
    update_time DATETIME NOT NULL,
    FOREIGN KEY (user_id) REFERENCES user(id)
);

-- 训练反馈表
CREATE TABLE IF NOT EXISTS training_feedback (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    plan_id BIGINT NOT NULL,
    difficulty_score INT NOT NULL,
    effectiveness_score INT NOT NULL,
    feeling VARCHAR(20) NOT NULL,
    suggestions TEXT,
    feedback_date DATETIME NOT NULL,
    create_time DATETIME NOT NULL,
    update_time DATETIME NOT NULL,
    FOREIGN KEY (user_id) REFERENCES user(id),
    FOREIGN KEY (plan_id) REFERENCES training_plan(id)
);

-- 动作视频表
CREATE TABLE IF NOT EXISTS exercise_video (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    exercise_name VARCHAR(255) NOT NULL,
    video_title VARCHAR(255) NOT NULL,
    description VARCHAR(500) NOT NULL,
    difficulty_level VARCHAR(50) NOT NULL,
    target_muscles VARCHAR(255) NOT NULL,
    duration INT NOT NULL,
    view_count INT NOT NULL DEFAULT 0,
    like_count INT NOT NULL DEFAULT 0,
    video_url VARCHAR(500) NOT NULL,
    create_time DATETIME NOT NULL,
    update_time DATETIME NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;