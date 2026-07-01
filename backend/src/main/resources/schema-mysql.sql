-- =============================================
-- 计算机专业实习 - 联系人管理系统 数据库建表脚本
-- 数据库：MySQL
-- =============================================

CREATE DATABASE IF NOT EXISTS ContactsDB DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE ContactsDB;

-- =============================================
-- 1. 用户信息表
-- =============================================
CREATE TABLE IF NOT EXISTS user_info (
    user_id CHAR(10) NOT NULL PRIMARY KEY,
    user_password VARCHAR(255) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- =============================================
-- 2. 用户图片信息表
-- =============================================
CREATE TABLE IF NOT EXISTS user_pic_info (
    pic_id CHAR(10) NOT NULL PRIMARY KEY,
    user_id CHAR(10) NOT NULL,
    pic_name VARCHAR(50) NOT NULL,
    CONSTRAINT FK_user_pic_user FOREIGN KEY (user_id) REFERENCES user_info(user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- =============================================
-- 3. 联系人信息表
-- =============================================
CREATE TABLE IF NOT EXISTS contact_info (
    ct_id CHAR(10) NOT NULL PRIMARY KEY,
    user_id CHAR(10) NOT NULL,
    ct_name VARCHAR(10) NOT NULL,
    ct_ad VARCHAR(100) NOT NULL,
    ct_yb VARCHAR(6) NOT NULL,
    ct_qq VARCHAR(11) NOT NULL,
    ct_wx VARCHAR(11) NOT NULL,
    ct_em VARCHAR(20) NOT NULL,
    ct_mf CHAR(2) NOT NULL,
    ct_birth VARCHAR(10) NOT NULL,
    ct_phone CHAR(11) NOT NULL,
    ct_delete INT DEFAULT 0,
    ct_favorite INT DEFAULT 0,
    ct_access_time DATETIME DEFAULT NULL,
    CONSTRAINT FK_contact_user FOREIGN KEY (user_id) REFERENCES user_info(user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- =============================================
-- 4. 联系人图片信息表
-- =============================================
CREATE TABLE IF NOT EXISTS contact_pic_info (
    pic_id VARCHAR(10) NOT NULL PRIMARY KEY,
    ct_id CHAR(10) NOT NULL,
    pic_name VARCHAR(50) NOT NULL,
    CONSTRAINT FK_contact_pic_contact FOREIGN KEY (ct_id) REFERENCES contact_info(ct_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- =============================================
-- 5. 用户设置表（主题、天气城市等账户级个性化配置）
-- =============================================
CREATE TABLE IF NOT EXISTS user_settings (
    user_id CHAR(10) NOT NULL PRIMARY KEY,
    settings_json MEDIUMTEXT NOT NULL,
    CONSTRAINT FK_user_settings_user FOREIGN KEY (user_id) REFERENCES user_info(user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- =============================================
-- 6. 联系人事项信息表
-- =============================================
CREATE TABLE IF NOT EXISTS matter_info (
    matter_id VARCHAR(10) NOT NULL PRIMARY KEY,
    ct_id CHAR(10) NOT NULL,
    matter_time DATETIME NOT NULL,
    matter VARCHAR(100) NOT NULL,
    matter_delete INT DEFAULT 0,
    repeat_type VARCHAR(10) DEFAULT NULL,
    repeat_end DATE DEFAULT NULL,
    CONSTRAINT FK_matter_contact FOREIGN KEY (ct_id) REFERENCES contact_info(ct_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- =============================================
-- 7. 联系人分组信息表
-- =============================================
CREATE TABLE IF NOT EXISTS group_info (
    group_id CHAR(10) NOT NULL PRIMARY KEY,
    user_id CHAR(10) NOT NULL,
    group_name VARCHAR(20) NOT NULL,
    group_color VARCHAR(7) DEFAULT '#0078D4',
    CONSTRAINT FK_group_user FOREIGN KEY (user_id) REFERENCES user_info(user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- =============================================
-- 8. 联系人-分组多对多关联表
-- =============================================
CREATE TABLE IF NOT EXISTS contact_group (
    ct_id CHAR(10) NOT NULL,
    group_id CHAR(10) NOT NULL,
    PRIMARY KEY (ct_id, group_id),
    CONSTRAINT FK_cg_contact FOREIGN KEY (ct_id) REFERENCES contact_info(ct_id) ON DELETE CASCADE,
    CONSTRAINT FK_cg_group FOREIGN KEY (group_id) REFERENCES group_info(group_id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
