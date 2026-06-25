-- ==============================================
-- 健身管理系统 - 三端完整数据库表（用户端/教练端/管理端）
-- ==============================================

-- 1. 用户表（核心表 - 三端共用）
CREATE TABLE IF NOT EXISTS `user` (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID',
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(255) NOT NULL COMMENT '密码（BCrypt加密）',
    email VARCHAR(100) UNIQUE COMMENT '邮箱',
    phone VARCHAR(20) COMMENT '手机号',
    nickname VARCHAR(50) COMMENT '昵称',
    avatar_url VARCHAR(500) COMMENT '头像URL',
    role VARCHAR(20) NOT NULL DEFAULT 'USER' COMMENT '角色：USER/COACH/ADMIN',
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE' COMMENT '状态：ACTIVE/INACTIVE/BLOCKED',
    
    -- 教练相关字段（教练端）
    trainer_id BIGINT COMMENT '关联教练ID（用户的专属教练）',
    coach_application_status VARCHAR(20) COMMENT '教练申请状态：PENDING/APPROVED/REJECTED',
    coach_application_time DATETIME COMMENT '教练申请时间',
    coach_application_reason TEXT COMMENT '教练申请理由',
    role_application_status VARCHAR(20) COMMENT '角色申请状态：PENDING/APPROVED/REJECTED',
    requested_role VARCHAR(20) COMMENT '申请的角色',
    role_application_reason TEXT COMMENT '角色申请理由',
    role_application_time DATETIME COMMENT '角色申请时间',
    coach_certification VARCHAR(500) COMMENT '教练资质证书URL',
    coach_specialty VARCHAR(200) COMMENT '教练专业领域',
    coach_introduction TEXT COMMENT '教练个人介绍',
    coach_rating DOUBLE DEFAULT 0 COMMENT '教练评分',
    coach_student_count INT DEFAULT 0 COMMENT '教练学员数量',
    
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_username (username),
    INDEX idx_role (role),
    INDEX idx_status (status),
    INDEX idx_trainer_id (trainer_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 2. 身体数据表（用户端）
CREATE TABLE IF NOT EXISTS body_data (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '身体数据ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    height DOUBLE COMMENT '身高(cm)',
    weight DOUBLE COMMENT '体重(kg)',
    age INT COMMENT '年龄',
    gender VARCHAR(10) COMMENT '性别',
    body_fat DOUBLE COMMENT '体脂率(%)',
    muscle_mass DOUBLE COMMENT '肌肉量(kg)',
    waist_circumference DOUBLE COMMENT '腰围(cm)',
    hip_circumference DOUBLE COMMENT '臀围(cm)',
    chest_circumference DOUBLE COMMENT '胸围(cm)',
    heart_rate INT COMMENT '心率',
    bone_mass DOUBLE COMMENT '骨量(kg)',
    basal_metabolic_rate INT COMMENT '基础代谢率',
    bmi DOUBLE COMMENT 'BMI指数',
    recorded_at DATE NOT NULL COMMENT '记录日期',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FOREIGN KEY (user_id) REFERENCES `user`(id),
    INDEX idx_user_id (user_id),
    INDEX idx_recorded_at (recorded_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='身体数据表';

-- 3. 健身目标表（用户端）
CREATE TABLE IF NOT EXISTS fitness_goal (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '健身目标ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    goal_type VARCHAR(50) NOT NULL COMMENT '目标类型：MUSCLE_GAIN/WEIGHT_LOSS/SHAPING/MAINTAIN',
    target_weight DOUBLE COMMENT '目标体重(kg)',
    target_body_fat DOUBLE COMMENT '目标体脂率(%)',
    target_muscle_mass DOUBLE COMMENT '目标肌肉量(kg)',
    start_date DATE COMMENT '开始日期',
    deadline DATE COMMENT '截止日期',
    current_progress DOUBLE DEFAULT 0 COMMENT '当前进度(%)',
    status VARCHAR(20) DEFAULT 'ACTIVE' COMMENT '状态：ACTIVE/COMPLETED/ABANDONED',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FOREIGN KEY (user_id) REFERENCES `user`(id),
    INDEX idx_user_id (user_id),
    INDEX idx_goal_type (goal_type),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='健身目标表';

-- 4. 训练计划表（用户端/教练端共用）
CREATE TABLE IF NOT EXISTS training_plan (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '训练计划ID',
    plan_name VARCHAR(255) NOT NULL COMMENT '计划名称',
    plan_description TEXT COMMENT '计划描述',
    user_id BIGINT NOT NULL COMMENT '用户ID（计划所有者）',
    coach_id BIGINT COMMENT '教练ID（教练创建的计划）',
    goal_type VARCHAR(50) NOT NULL COMMENT '目标类型',
    week_count INT NOT NULL COMMENT '训练周数',
    status VARCHAR(20) DEFAULT 'ACTIVE' COMMENT '状态：ACTIVE/COMPLETED/PAUSED',
    is_custom BOOLEAN DEFAULT FALSE COMMENT '是否自定义',
    is_template BOOLEAN DEFAULT FALSE COMMENT '是否为模板（供教练使用）',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FOREIGN KEY (user_id) REFERENCES `user`(id),
    FOREIGN KEY (coach_id) REFERENCES `user`(id),
    INDEX idx_user_id (user_id),
    INDEX idx_coach_id (coach_id),
    INDEX idx_status (status),
    INDEX idx_goal_type (goal_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='训练计划表';

-- 5. 训练计划详情表（用户端/教练端共用）
CREATE TABLE IF NOT EXISTS training_plan_detail (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '训练计划详情ID',
    plan_id BIGINT NOT NULL COMMENT '训练计划ID',
    day_of_week INT NOT NULL COMMENT '星期几(1-7)',
    exercise_name VARCHAR(255) NOT NULL COMMENT '动作名称',
    sets INT NOT NULL COMMENT '组数',
    reps INT NOT NULL COMMENT '次数',
    rest_time INT COMMENT '休息时间(秒)',
    weight DOUBLE COMMENT '重量(kg)',
    duration INT COMMENT '时长(分钟)',
    sequence INT NOT NULL COMMENT '顺序',
    video_url VARCHAR(500) COMMENT '动作视频URL',
    tips TEXT COMMENT '动作提示',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FOREIGN KEY (plan_id) REFERENCES training_plan(id) ON DELETE CASCADE,
    INDEX idx_plan_id (plan_id),
    INDEX idx_day_of_week (day_of_week)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='训练计划详情表';

-- 6. 训练记录表（用户端）
CREATE TABLE IF NOT EXISTS training_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '训练记录ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    plan_id BIGINT COMMENT '训练计划ID',
    record_date DATE NOT NULL COMMENT '训练日期',
    exercise_name VARCHAR(255) NOT NULL COMMENT '动作名称',
    sets INT NOT NULL COMMENT '完成组数',
    reps INT NOT NULL COMMENT '完成次数',
    weight DOUBLE COMMENT '使用重量(kg)',
    duration INT NOT NULL COMMENT '训练时长(分钟)',
    calories_burned INT COMMENT '消耗卡路里',
    training_type VARCHAR(50) COMMENT '训练类型',
    feeling VARCHAR(20) COMMENT '训练感受：EASY/MEDIUM/HARD/EXHAUSTED',
    notes TEXT COMMENT '备注',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FOREIGN KEY (user_id) REFERENCES `user`(id),
    FOREIGN KEY (plan_id) REFERENCES training_plan(id),
    INDEX idx_user_id (user_id),
    INDEX idx_record_date (record_date),
    INDEX idx_plan_id (plan_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='训练记录表';

-- 7. 训练进度表（用户端）
CREATE TABLE IF NOT EXISTS training_progress (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '训练进度ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    plan_id BIGINT NOT NULL COMMENT '训练计划ID',
    week_number INT NOT NULL COMMENT '第几周',
    day_number INT NOT NULL COMMENT '第几天',
    is_completed BOOLEAN DEFAULT FALSE COMMENT '是否完成',
    completed_at DATETIME COMMENT '完成时间',
    notes TEXT COMMENT '备注',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FOREIGN KEY (user_id) REFERENCES `user`(id),
    FOREIGN KEY (plan_id) REFERENCES training_plan(id) ON DELETE CASCADE,
    INDEX idx_user_id (user_id),
    INDEX idx_plan_id (plan_id),
    UNIQUE KEY uk_plan_week_day (plan_id, week_number, day_number)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='训练进度表';

-- 8. 训练反馈表（用户端/教练端共用）
CREATE TABLE IF NOT EXISTS training_feedback (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '训练反馈ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    plan_id BIGINT NOT NULL COMMENT '训练计划ID',
    record_id BIGINT COMMENT '训练记录ID',
    difficulty_score INT NOT NULL COMMENT '难度评分(1-5)',
    effectiveness_score INT NOT NULL COMMENT '效果评分(1-5)',
    feeling VARCHAR(20) NOT NULL COMMENT '感受：EASY/MEDIUM/HARD/EXHAUSTED',
    suggestions TEXT COMMENT '建议',
    coach_reply TEXT COMMENT '教练回复',
    feedback_date DATETIME NOT NULL COMMENT '反馈日期',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FOREIGN KEY (user_id) REFERENCES `user`(id),
    FOREIGN KEY (plan_id) REFERENCES training_plan(id),
    INDEX idx_user_id (user_id),
    INDEX idx_plan_id (plan_id),
    INDEX idx_feedback_date (feedback_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='训练反馈表';

-- 9. 饮食偏好表（用户端）
CREATE TABLE IF NOT EXISTS diet_preference (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '饮食偏好ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    diet_type VARCHAR(50) COMMENT '饮食类型：LOW_CARB/HIGH_PROTEIN/VEGETARIAN/VEGAN/KETO',
    cuisine_preference VARCHAR(100) COMMENT '菜系偏好',
    allergies VARCHAR(200) COMMENT '过敏食物',
    dislike_foods VARCHAR(200) COMMENT '不喜欢的食物',
    is_vegetarian TINYINT DEFAULT 0 COMMENT '是否素食',
    meals_per_day INT DEFAULT 3 COMMENT '每日餐数',
    snacks_preference VARCHAR(50) COMMENT '零食偏好',
    hydration_goal INT DEFAULT 2000 COMMENT '每日饮水量目标(ml)',
    notes TEXT COMMENT '备注',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FOREIGN KEY (user_id) REFERENCES `user`(id),
    INDEX idx_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='饮食偏好表';

-- 10. 饮食记录表（用户端）
CREATE TABLE IF NOT EXISTS dietary_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '饮食记录ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    meal_type VARCHAR(50) NOT NULL COMMENT '餐次类型：BREAKFAST/LUNCH/DINNER/SNACK',
    food_name VARCHAR(100) NOT NULL COMMENT '食物名称',
    calories DOUBLE COMMENT '热量(千卡)',
    protein DOUBLE COMMENT '蛋白质(g)',
    carbohydrate DOUBLE COMMENT '碳水化合物(g)',
    fat DOUBLE COMMENT '脂肪(g)',
    portion_size DOUBLE COMMENT '份量',
    unit VARCHAR(20) COMMENT '单位',
    meal_time DATETIME NOT NULL COMMENT '用餐时间',
    notes TEXT COMMENT '备注',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FOREIGN KEY (user_id) REFERENCES `user`(id),
    INDEX idx_user_id (user_id),
    INDEX idx_meal_time (meal_time),
    INDEX idx_meal_type (meal_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='饮食记录表';

-- 11. 营养计划表（用户端）
CREATE TABLE IF NOT EXISTS nutrition_plan (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '营养计划ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    plan_name VARCHAR(255) NOT NULL COMMENT '计划名称',
    daily_calories INT NOT NULL COMMENT '每日热量目标(千卡)',
    protein_ratio DOUBLE NOT NULL COMMENT '蛋白质占比(%)',
    carb_ratio DOUBLE NOT NULL COMMENT '碳水占比(%)',
    fat_ratio DOUBLE NOT NULL COMMENT '脂肪占比(%)',
    start_date DATE NOT NULL COMMENT '开始日期',
    end_date DATE COMMENT '结束日期',
    status VARCHAR(20) DEFAULT 'ACTIVE' COMMENT '状态：ACTIVE/COMPLETED/PAUSED',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FOREIGN KEY (user_id) REFERENCES `user`(id),
    INDEX idx_user_id (user_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='营养计划表';

-- 12. 成就表（用户端/教练端共用）
CREATE TABLE IF NOT EXISTS achievement (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '成就ID',
    achievement_name VARCHAR(255) NOT NULL COMMENT '成就名称',
    description VARCHAR(500) NOT NULL COMMENT '成就描述',
    type VARCHAR(50) NOT NULL COMMENT '成就类型：TRAINING/DIET/STREAK/SPECIAL/COACH',
    `condition` VARCHAR(50) NOT NULL COMMENT '解锁条件',
    icon VARCHAR(50) NOT NULL COMMENT '成就图标',
    points INT DEFAULT 0 COMMENT '成就积分',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_type (type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='成就表';

-- 13. 用户成就关联表（用户端/教练端共用）
CREATE TABLE IF NOT EXISTS user_achievement (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '用户成就关联ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    achievement_id BIGINT NOT NULL COMMENT '成就ID',
    unlock_time DATETIME NOT NULL COMMENT '解锁时间',
    is_completed BOOLEAN DEFAULT TRUE COMMENT '是否完成',
    progress INT DEFAULT 100 COMMENT '完成进度(%)',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FOREIGN KEY (user_id) REFERENCES `user`(id),
    FOREIGN KEY (achievement_id) REFERENCES achievement(id),
    UNIQUE KEY uk_user_achievement (user_id, achievement_id),
    INDEX idx_user_id (user_id),
    INDEX idx_achievement_id (achievement_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户成就关联表';

-- 14. 饮食建议表（用户端/教练端共用）
CREATE TABLE IF NOT EXISTS dietary_advice (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '饮食建议ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    coach_id BIGINT COMMENT '教练ID（教练给出的建议）',
    advice_content TEXT NOT NULL COMMENT '建议内容',
    advice_date DATETIME NOT NULL COMMENT '建议日期',
    status VARCHAR(20) DEFAULT 'ACTIVE' COMMENT '状态：ACTIVE/ARCHIVED',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FOREIGN KEY (user_id) REFERENCES `user`(id),
    FOREIGN KEY (coach_id) REFERENCES `user`(id),
    INDEX idx_user_id (user_id),
    INDEX idx_coach_id (coach_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='饮食建议表';

-- 15. 聊天室表（社交模块 - 用户端/教练端共用）
CREATE TABLE IF NOT EXISTS chat_room (
    id INTEGER PRIMARY KEY AUTO_INCREMENT COMMENT '聊天室ID',
    room_name VARCHAR(100) COMMENT '聊天室名称',
    room_type VARCHAR(20) COMMENT '类型：PRIVATE/GROUP/COACH',
    creator_id INTEGER COMMENT '创建者ID',
    status VARCHAR(20) DEFAULT 'ACTIVE' COMMENT '状态：ACTIVE/INACTIVE',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_creator_id (creator_id),
    INDEX idx_room_type (room_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='聊天室表';

-- 16. 聊天室成员表（社交模块）
CREATE TABLE IF NOT EXISTS chat_room_member (
    id INTEGER PRIMARY KEY AUTO_INCREMENT COMMENT '成员ID',
    room_id INTEGER NOT NULL COMMENT '聊天室ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    join_time DATETIME NOT NULL COMMENT '加入时间',
    role VARCHAR(20) DEFAULT 'MEMBER' COMMENT '角色：ADMIN/MEMBER',
    FOREIGN KEY (room_id) REFERENCES chat_room(id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES `user`(id),
    UNIQUE KEY uk_room_user (room_id, user_id),
    INDEX idx_room_id (room_id),
    INDEX idx_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='聊天室成员表';

-- 17. 训练聊天表（社交模块）
CREATE TABLE IF NOT EXISTS training_chat (
    id INTEGER PRIMARY KEY AUTO_INCREMENT COMMENT '聊天记录ID',
    room_id INTEGER NOT NULL COMMENT '聊天室ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    message TEXT NOT NULL COMMENT '消息内容',
    send_time DATETIME NOT NULL COMMENT '发送时间',
    FOREIGN KEY (room_id) REFERENCES chat_room(id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES `user`(id),
    INDEX idx_room_id (room_id),
    INDEX idx_user_id (user_id),
    INDEX idx_send_time (send_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='训练聊天表';

-- 18. 好友关系表（社交模块 - 用户端）
CREATE TABLE IF NOT EXISTS friend (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '好友关系ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    friend_id BIGINT NOT NULL COMMENT '好友ID',
    status VARCHAR(20) DEFAULT 'PENDING' COMMENT '状态：PENDING/ACCEPTED/REJECTED',
    request_time DATETIME NOT NULL COMMENT '请求时间',
    accept_time DATETIME COMMENT '接受时间',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FOREIGN KEY (user_id) REFERENCES `user`(id),
    FOREIGN KEY (friend_id) REFERENCES `user`(id),
    UNIQUE KEY uk_user_friend (user_id, friend_id),
    INDEX idx_user_id (user_id),
    INDEX idx_friend_id (friend_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='好友关系表';

-- 19. 动态表（社交模块 - 用户端）
CREATE TABLE IF NOT EXISTS social_post (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '动态ID',
    user_id BIGINT NOT NULL COMMENT '发布者ID',
    content TEXT COMMENT '动态内容',
    image_urls VARCHAR(1000) COMMENT '图片URL（逗号分隔）',
    likes_count INT DEFAULT 0 COMMENT '点赞数',
    comments_count INT DEFAULT 0 COMMENT '评论数',
    visibility VARCHAR(20) DEFAULT 'PUBLIC' COMMENT '可见性：PUBLIC/FRIENDS/PRIVATE',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FOREIGN KEY (user_id) REFERENCES `user`(id),
    INDEX idx_user_id (user_id),
    INDEX idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='动态表';

-- 20. 动态评论表（社交模块）
CREATE TABLE IF NOT EXISTS post_comment (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '评论ID',
    post_id BIGINT NOT NULL COMMENT '动态ID',
    user_id BIGINT NOT NULL COMMENT '评论者ID',
    content TEXT NOT NULL COMMENT '评论内容',
    parent_id BIGINT COMMENT '父评论ID（回复）',
    likes_count INT DEFAULT 0 COMMENT '点赞数',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FOREIGN KEY (post_id) REFERENCES social_post(id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES `user`(id),
    FOREIGN KEY (parent_id) REFERENCES post_comment(id),
    INDEX idx_post_id (post_id),
    INDEX idx_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='动态评论表';

-- 21. 动态点赞表（社交模块）
CREATE TABLE IF NOT EXISTS post_like (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '点赞ID',
    post_id BIGINT NOT NULL COMMENT '动态ID',
    user_id BIGINT NOT NULL COMMENT '点赞者ID',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '点赞时间',
    FOREIGN KEY (post_id) REFERENCES social_post(id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES `user`(id),
    UNIQUE KEY uk_post_user (post_id, user_id),
    INDEX idx_post_id (post_id),
    INDEX idx_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='动态点赞表';

-- 22. 系统配置表（管理端）
CREATE TABLE IF NOT EXISTS system_config (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '配置ID',
    config_key VARCHAR(100) NOT NULL UNIQUE COMMENT '配置键',
    config_value VARCHAR(1000) COMMENT '配置值',
    description VARCHAR(500) COMMENT '配置描述',
    config_type VARCHAR(20) DEFAULT 'STRING' COMMENT '配置类型：STRING/NUMBER/BOOLEAN',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_config_key (config_key)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统配置表';

-- 23. 日志表（管理端）
CREATE TABLE IF NOT EXISTS system_log (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '日志ID',
    user_id BIGINT COMMENT '操作用户ID',
    operation_type VARCHAR(50) NOT NULL COMMENT '操作类型：LOGIN/LOGOUT/CREATE/UPDATE/DELETE/EXPORT',
    operation_module VARCHAR(50) COMMENT '操作模块',
    operation_desc VARCHAR(500) COMMENT '操作描述',
    ip_address VARCHAR(50) COMMENT 'IP地址',
    user_agent VARCHAR(500) COMMENT '用户代理',
    success BOOLEAN DEFAULT TRUE COMMENT '是否成功',
    error_msg VARCHAR(500) COMMENT '错误信息',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
    FOREIGN KEY (user_id) REFERENCES `user`(id),
    INDEX idx_user_id (user_id),
    INDEX idx_operation_type (operation_type),
    INDEX idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统日志表';

-- ==============================================
-- 三端功能覆盖说明
-- ==============================================
-- 用户端 (USER):
--   - 用户注册/登录、身体数据管理、健身目标设定、训练计划查看/执行
--   - 训练记录、训练进度跟踪、训练反馈、饮食记录、营养计划
--   - 成就系统、好友社交、动态发布、聊天室
--   
-- 教练端 (COACH):
--   - 教练申请与认证、学员管理、训练计划模板创建
--   - 在线指导、训练反馈回复、饮食建议、聊天室管理
--   - 教练成就系统、学员统计
--   
-- 管理端 (ADMIN):
--   - 用户管理、教练审核、系统配置、日志监控
--   - 数据统计、系统维护、权限管理
--
-- ==============================================
-- 表关系说明
-- ==============================================
-- user (1) ─── (*) body_data           -- 用户-身体数据
-- user (1) ─── (*) fitness_goal        -- 用户-健身目标
-- user (1) ─── (*) training_plan       -- 用户-训练计划
-- user (1) ─── (*) training_record     -- 用户-训练记录
-- user (1) ─── (*) training_feedback   -- 用户-训练反馈
-- user (1) ─── (1) diet_preference     -- 用户-饮食偏好
-- user (1) ─── (*) dietary_record      -- 用户-饮食记录
-- user (1) ─── (*) nutrition_plan      -- 用户-营养计划
-- user (1) ─── (*) dietary_advice      -- 用户-饮食建议
-- user (1) ─── (*) user_achievement    -- 用户-用户成就
-- user (1) ─── (*) social_post         -- 用户-动态
-- user (1) ─── (*) friend              -- 用户-好友关系
-- user (1) ─── (*) chat_room_member    -- 用户-聊天室成员
-- 
-- training_plan (1) ─── (*) training_plan_detail  -- 训练计划-计划详情
-- training_plan (1) ─── (*) training_progress     -- 训练计划-训练进度
-- 
-- achievement (1) ─── (*) user_achievement        -- 成就-用户成就
-- 
-- chat_room (1) ─── (*) chat_room_member         -- 聊天室-成员
-- chat_room (1) ─── (*) training_chat            -- 聊天室-聊天记录
-- 
-- social_post (1) ─── (*) post_comment           -- 动态-评论
-- social_post (1) ─── (*) post_like              -- 动态-点赞
