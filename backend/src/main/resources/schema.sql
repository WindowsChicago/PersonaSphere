-- =============================================
-- 计算机专业实习 - 联系人管理系统 数据库建表脚本
-- 数据库：SQL Server
-- =============================================

-- 创建数据库
IF NOT EXISTS (SELECT name FROM sys.databases WHERE name = N'ContactsDB')
BEGIN
    CREATE DATABASE ContactsDB;
END
GO

USE ContactsDB;
GO

-- =============================================
-- 1. 用户信息表
-- =============================================
IF NOT EXISTS (SELECT * FROM sysobjects WHERE name='user_info' AND xtype='U')
BEGIN
    CREATE TABLE user_info (
        user_id CHAR(10) NOT NULL PRIMARY KEY,
        user_password VARCHAR(255) NOT NULL
    );
END
GO

-- =============================================
-- 2. 用户图片信息表
-- =============================================
IF NOT EXISTS (SELECT * FROM sysobjects WHERE name='user_pic_info' AND xtype='U')
BEGIN
    CREATE TABLE user_pic_info (
        pic_id CHAR(10) NOT NULL PRIMARY KEY,
        user_id CHAR(10) NOT NULL,
        pic_name VARCHAR(50) NOT NULL,
        CONSTRAINT FK_user_pic_user FOREIGN KEY (user_id) REFERENCES user_info(user_id)
    );
END
GO

-- =============================================
-- 3. 联系人信息表
-- =============================================
IF NOT EXISTS (SELECT * FROM sysobjects WHERE name='contact_info' AND xtype='U')
BEGIN
    CREATE TABLE contact_info (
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
    );
END
GO

-- =============================================
-- 4. 联系人图片信息表
-- =============================================
IF NOT EXISTS (SELECT * FROM sysobjects WHERE name='contact_pic_info' AND xtype='U')
BEGIN
    CREATE TABLE contact_pic_info (
        pic_id VARCHAR(10) NOT NULL PRIMARY KEY,
        ct_id CHAR(10) NOT NULL,
        pic_name VARCHAR(50) NOT NULL,
        CONSTRAINT FK_contact_pic_contact FOREIGN KEY (ct_id) REFERENCES contact_info(ct_id)
    );
END
GO

-- =============================================
-- 5. 用户设置表（主题、天气城市等账户级个性化配置）
-- =============================================
IF NOT EXISTS (SELECT * FROM sysobjects WHERE name='user_settings' AND xtype='U')
BEGIN
    CREATE TABLE user_settings (
        user_id CHAR(10) NOT NULL PRIMARY KEY,
        settings_json NVARCHAR(MAX) NOT NULL,
        CONSTRAINT FK_user_settings_user FOREIGN KEY (user_id) REFERENCES user_info(user_id)
    );
END
GO

-- =============================================
-- 6. 联系人事项信息表（原表5，因插入user_settings表编号后移）
-- =============================================
IF NOT EXISTS (SELECT * FROM sysobjects WHERE name='matter_info' AND xtype='U')
BEGIN
    CREATE TABLE matter_info (
        matter_id VARCHAR(10) NOT NULL PRIMARY KEY,
        ct_id CHAR(10) NOT NULL,
        matter_time DATETIME NOT NULL,
        matter VARCHAR(100) NOT NULL,
        matter_delete INT DEFAULT 0,
        repeat_type VARCHAR(10) DEFAULT NULL,
        repeat_end DATE DEFAULT NULL,
        CONSTRAINT FK_matter_contact FOREIGN KEY (ct_id) REFERENCES contact_info(ct_id)
    );
END
GO

-- =============================================
-- 7. 联系人分组信息表
-- =============================================
IF NOT EXISTS (SELECT * FROM sysobjects WHERE name='group_info' AND xtype='U')
BEGIN
    CREATE TABLE group_info (
        group_id CHAR(10) NOT NULL PRIMARY KEY,
        user_id CHAR(10) NOT NULL,
        group_name VARCHAR(20) NOT NULL,
        group_color VARCHAR(7) DEFAULT '#0078D4',
        CONSTRAINT FK_group_user FOREIGN KEY (user_id) REFERENCES user_info(user_id)
    );
END
GO

-- =============================================
-- 8. 联系人-分组多对多关联表
-- =============================================
IF NOT EXISTS (SELECT * FROM sysobjects WHERE name='contact_group' AND xtype='U')
BEGIN
    CREATE TABLE contact_group (
        ct_id CHAR(10) NOT NULL,
        group_id CHAR(10) NOT NULL,
        PRIMARY KEY (ct_id, group_id),
        CONSTRAINT FK_cg_contact FOREIGN KEY (ct_id) REFERENCES contact_info(ct_id) ON DELETE CASCADE,
        CONSTRAINT FK_cg_group FOREIGN KEY (group_id) REFERENCES group_info(group_id) ON DELETE CASCADE
    );
END
GO

-- =============================================-- 兼容已有数据库：扩大 pic_name 列宽
-- =============================================
IF EXISTS (SELECT * FROM sysobjects WHERE name='user_pic_info' AND xtype='U')
BEGIN
    ALTER TABLE user_pic_info ALTER COLUMN pic_name VARCHAR(50) NOT NULL;
END
IF EXISTS (SELECT * FROM sysobjects WHERE name='contact_pic_info' AND xtype='U')
BEGIN
    ALTER TABLE contact_pic_info ALTER COLUMN pic_name VARCHAR(50) NOT NULL;
END
GO

-- =============================================-- 初始测试数据
-- =============================================
IF NOT EXISTS (SELECT * FROM user_info WHERE user_id = 'admin')
BEGIN
    INSERT INTO user_info (user_id, user_password) VALUES ('admin', '123456');
    INSERT INTO user_info (user_id, user_password) VALUES ('user01', '123456');

    INSERT INTO user_pic_info (pic_id, user_id, pic_name) VALUES ('UP001', 'admin', 'default.png');

    INSERT INTO contact_info (ct_id, user_id, ct_name, ct_ad, ct_yb, ct_qq, ct_wx, ct_em, ct_mf, ct_birth, ct_phone, ct_delete)
    VALUES ('CT001', 'admin', N'张三', N'北京市朝阳区', '100001', '123456789', 'zhangsanwx', 'zhangsan@qq.com', N'男', '1990-01-15', '13800138001', 0);

    INSERT INTO contact_info (ct_id, user_id, ct_name, ct_ad, ct_yb, ct_qq, ct_wx, ct_em, ct_mf, ct_birth, ct_phone, ct_delete)
    VALUES ('CT002', 'admin', N'李四', N'上海市浦东新区', '200001', '987654321', 'lisiwx', 'lisi@qq.com', N'女', '1992-05-20', '13900139002', 0);

    INSERT INTO contact_info (ct_id, user_id, ct_name, ct_ad, ct_yb, ct_qq, ct_wx, ct_em, ct_mf, ct_birth, ct_phone, ct_delete)
    VALUES ('CT003', 'admin', N'王五', N'广州市天河区', '510001', '555666777', 'wangwuwx', 'wangwu@qq.com', N'男', '1988-12-01', '13700137003', 1);

    INSERT INTO contact_pic_info (pic_id, ct_id, pic_name) VALUES ('CP001', 'CT001', 'default.png');
    INSERT INTO contact_pic_info (pic_id, ct_id, pic_name) VALUES ('CP002', 'CT002', 'default.png');

    INSERT INTO matter_info (matter_id, ct_id, matter_time, matter, matter_delete)
    VALUES ('M001', 'CT001', '2026-06-20 10:00:00', N'与张三开会讨论项目进度', 0);

    INSERT INTO matter_info (matter_id, ct_id, matter_time, matter, matter_delete)
    VALUES ('M002', 'CT001', '2026-06-25 14:00:00', N'发送合同给张三', 1);

    INSERT INTO matter_info (matter_id, ct_id, matter_time, matter, matter_delete)
    VALUES ('M003', 'CT002', '2026-06-18 09:00:00', N'与李四面谈合作', 2);
END
GO
