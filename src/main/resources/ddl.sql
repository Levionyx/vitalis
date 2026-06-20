-- 健康管家 — users 表 DDL
-- 与 SQL.md 第 1 节保持一致
-- 数据库:vitalis (需提前 CREATE DATABASE)

CREATE TABLE IF NOT EXISTS `users` (
  `id`            VARCHAR(64)  NOT NULL                COMMENT '用户ID',
  `nickname`      VARCHAR(32)  NOT NULL                COMMENT '昵称',
  `password_hash` VARCHAR(128) NOT NULL                COMMENT 'SHA-256 hex of password',
  `avatar`        MEDIUMTEXT            DEFAULT NULL   COMMENT 'base64 或 URL',
  `created_at`    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at`    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_users_nickname` (`nickname`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';
