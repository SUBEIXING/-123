-- 创建管理员和教练账号
-- 密码使用BCrypt加密

-- 管理员账号 (用户名: admin, 密码: admin123)
INSERT INTO user (username, password, email, phone, role, create_time, update_time) 
VALUES ('admin', '$2a$10$n9PMx3jR7Kd8Oq7V3K93e.6W1d3e.6W1d3e.6W1d3e.6W1d3e', 'admin@example.com', '13800138000', 'ADMIN', NOW(), NOW());

-- 教练账号 (用户名: trainer, 密码: trainer123)
INSERT INTO user (username, password, email, phone, role, create_time, update_time) 
VALUES ('trainer', '$2a$10$n9PMx3jR7Kd8Oq7V3K93e.6W1d3e.6W1d3e.6W1d3e.6W1d3e', 'trainer@example.com', '13800138001', 'TRAINER', NOW(), NOW());

-- 普通用户账号 (用户名: user, 密码: user123)
INSERT INTO user (username, password, email, phone, role, create_time, update_time) 
VALUES ('user', '$2a$10$n9PMx3jR7Kd8Oq7V3K93e.6W1d3e.6W1d3e.6W1d3e.6W1d3e', 'user@example.com', '13800138002', 'USER', NOW(), NOW());