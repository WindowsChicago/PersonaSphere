-- =============================================
-- 数据库安全升级迁移脚本 v2.0
-- 适用场景：从旧版本升级到带密码加密 + JWT 的版本
-- =============================================

-- 1. 扩展 user_password 字段长度以容纳 BCrypt 哈希值（60字符）
--    BCrypt 哈希示例: $2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy
ALTER TABLE user_info ALTER COLUMN user_password VARCHAR(255) NOT NULL;
-- MySQL 版本: ALTER TABLE user_info MODIFY user_password VARCHAR(255) NOT NULL;

-- 2. 注意：已有用户的明文密码不会自动转换
--    系统会在这些用户首次成功登录时自动将其密码升级为 BCrypt 哈希
--    无需手动操作
