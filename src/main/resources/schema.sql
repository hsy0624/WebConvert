-- ==========================================
-- Web格式转化工具 - 数据库建表脚本
-- ==========================================
-- 说明：
--   如果使用 H2 内存数据库（默认配置），JPA 会自动建表，无需手动执行此脚本。
--   如果使用 MySQL，请先创建数据库，然后执行此脚本。
-- ==========================================

-- 创建数据库（MySQL 专用）
CREATE DATABASE IF NOT EXISTS web_converter
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_unicode_ci;

USE web_converter;

-- ==========================================
-- 用户表 sys_user
-- 存储用户账号信息，密码使用 BCrypt 加密
-- ==========================================
CREATE TABLE IF NOT EXISTS sys_user (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    username    VARCHAR(50)  NOT NULL UNIQUE       COMMENT '用户名（唯一）',
    password    VARCHAR(255) NOT NULL              COMMENT '密码（BCrypt加密）',
    email       VARCHAR(100) UNIQUE                COMMENT '邮箱（唯一，可为空）',
    enabled     BOOLEAN      NOT NULL DEFAULT TRUE COMMENT '账户状态：1启用/0禁用',
    created_at  DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) COMMENT='用户表';

-- ==========================================
-- 转换记录表 conversion_record
-- 记录每次格式转换的详细信息
-- ==========================================
CREATE TABLE IF NOT EXISTS conversion_record (
    id                BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    user_id           BIGINT       NOT NULL              COMMENT '用户ID，关联sys_user.id',
    username          VARCHAR(50)                        COMMENT '用户名（冗余字段）',
    convert_type      VARCHAR(20)  NOT NULL              COMMENT '转换类型：IMAGE/AUDIO',
    original_filename VARCHAR(255) NOT NULL              COMMENT '原始文件名',
    source_format     VARCHAR(20)  NOT NULL              COMMENT '原始格式（如png、mp3）',
    target_format     VARCHAR(20)  NOT NULL              COMMENT '目标格式（如webp、flac）',
    file_size         BIGINT                             COMMENT '原始文件大小（字节）',
    status            VARCHAR(20)  NOT NULL              COMMENT '状态：SUCCESS/FAILED',
    error_message     VARCHAR(500)                       COMMENT '错误信息（失败时填写）',
    output_path       VARCHAR(500)                       COMMENT '输出文件路径',
    created_at        DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',

    -- 外键约束（可选，增强数据一致性）
    CONSTRAINT fk_record_user FOREIGN KEY (user_id) REFERENCES sys_user(id)
) COMMENT='格式转换记录表';

-- 为常用查询添加索引
CREATE INDEX idx_record_user_id ON conversion_record(user_id);
CREATE INDEX idx_record_type ON conversion_record(convert_type);
CREATE INDEX idx_record_created ON conversion_record(created_at DESC);

-- ==========================================
-- 测试数据（可选）
-- ==========================================
-- 插入一个测试用户（密码为 "123456" 的 BCrypt 加密值）
-- INSERT INTO sys_user (username, password, email, enabled)
-- VALUES ('testuser', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'test@example.com', TRUE);
