-- ============================================
-- MindTrack 数据库表结构设计
-- 数据库名: mindtrack
-- ============================================

CREATE DATABASE IF NOT EXISTS mindtrack 
DEFAULT CHARACTER SET utf8mb4 
COLLATE utf8mb4_unicode_ci;

USE mindtrack;

-- ============================================
-- 1. 用户表
-- ============================================
CREATE TABLE IF NOT EXISTS `user` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '用户ID',
    `username` VARCHAR(50) NOT NULL COMMENT '用户名',
    `password` VARCHAR(255) NOT NULL COMMENT '密码（加密存储）',
    `nickname` VARCHAR(50) DEFAULT NULL COMMENT '昵称',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

-- ============================================
-- 2. 患者表
-- ============================================
CREATE TABLE IF NOT EXISTS `patient` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '患者ID',
    `user_id` BIGINT NOT NULL COMMENT '所属用户ID',
    `name` VARCHAR(50) NOT NULL COMMENT '患者姓名',
    `diagnosis` VARCHAR(100) DEFAULT NULL COMMENT '诊断类型（如：抑郁症、双相情感障碍等）',
    `birth_date` DATE DEFAULT NULL COMMENT '出生日期',
    `gender` TINYINT DEFAULT NULL COMMENT '性别：0-未知，1-男，2-女',
    `notes` TEXT DEFAULT NULL COMMENT '备注信息',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='患者表';

-- ============================================
-- 3. 发作记录表
-- ============================================
CREATE TABLE IF NOT EXISTS `episode` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '记录ID',
    `patient_id` BIGINT NOT NULL COMMENT '患者ID',
    `recorder_type` VARCHAR(20) NOT NULL DEFAULT 'self' COMMENT '记录人类型：self-本人，partner-伴侣/家人',
    `episode_time` DATETIME NOT NULL COMMENT '发作时间',
    `intensity` TINYINT NOT NULL COMMENT '发作强度：1-5',
    `duration` VARCHAR(20) NOT NULL COMMENT '持续时间：<10min / 10-30min / >30min',
    `triggers` JSON DEFAULT NULL COMMENT '诱因（多选，JSON数组）',
    `emotion_types` JSON DEFAULT NULL COMMENT '情绪类型（多选，JSON数组）',
    `behaviors` JSON DEFAULT NULL COMMENT '行为表现（多选，JSON数组）',
    `description` TEXT DEFAULT NULL COMMENT '简要经过描述',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_patient_id` (`patient_id`),
    KEY `idx_episode_time` (`episode_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='发作记录表';

-- ============================================
-- 初始化测试数据
-- ============================================

-- 插入测试用户（密码为：123456，使用BCrypt加密）
INSERT INTO `user` (`username`, `password`, `nickname`) VALUES 
('test', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', '测试用户')
ON DUPLICATE KEY UPDATE nickname = '测试用户';

-- 插入测试患者
INSERT INTO `patient` (`user_id`, `name`, `diagnosis`, `gender`, `notes`) VALUES 
(1, '小明', '抑郁症', 1, '测试患者数据');

-- 插入测试发作记录
INSERT INTO `episode` (`patient_id`, `recorder_type`, `episode_time`, `intensity`, `duration`, `triggers`, `emotion_types`, `behaviors`, `description`) VALUES 
(1, 'self', '2024-01-15 14:30:00', 3, '10-30min', 
 '["争吵", "被否定"]', 
 '["易怒", "崩溃大哭"]', 
 '["情绪失控", "离开现场"]', 
 '因为工作上的事情和同事发生争执，感觉被否定后情绪崩溃'),
(1, 'partner', '2024-01-20 22:00:00', 4, '>30min', 
 '["家庭相关", "生理因素"]', 
 '["自责", "冷漠"]', 
 '["冷战", "回避沟通"]', 
 '晚上因为家庭琐事争吵，之后一直冷战');
