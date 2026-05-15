-- 创建饮食偏好表
CREATE TABLE IF NOT EXISTS diet_preference (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    diet_type VARCHAR(50),
    cuisine_preference VARCHAR(100),
    allergies VARCHAR(200),
    dislike_foods VARCHAR(200),
    is_vegetarian TINYINT DEFAULT 0,
    meals_per_day INT DEFAULT 3,
    snacks_preference VARCHAR(50),
    hydration_goal INT DEFAULT 2000,
    notes TEXT,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_user_id (user_id)
);

-- 创建饮食记录表
CREATE TABLE IF NOT EXISTS dietary_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    meal_type VARCHAR(50) NOT NULL,
    food_name VARCHAR(100) NOT NULL,
    calories DOUBLE,
    protein DOUBLE,
    carbohydrate DOUBLE,
    fat DOUBLE,
    portion_size DOUBLE,
    unit VARCHAR(20),
    meal_time DATETIME NOT NULL,
    notes TEXT,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_user_id (user_id),
    INDEX idx_meal_time (meal_time)
);

-- 创建饮食分析表
CREATE TABLE IF NOT EXISTS diet_analysis (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    analysis_date DATE NOT NULL,
    total_calories DOUBLE,
    total_protein DOUBLE,
    total_carbohydrate DOUBLE,
    total_fat DOUBLE,
    avg_calories_per_day DOUBLE,
    protein_percentage DOUBLE,
    carb_percentage DOUBLE,
    fat_percentage DOUBLE,
    meal_count INT,
    analysis_result TEXT,
    suggestions TEXT,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_user_id (user_id),
    INDEX idx_analysis_date (analysis_date)
);