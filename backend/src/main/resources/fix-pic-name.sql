-- =============================================
-- 头像BUG修复脚本（针对已建库的情况）
-- 扩大 pic_name 列宽以容纳完整文件名
-- =============================================
USE ContactsDB;
GO

-- 扩大用户图片信息表 pic_name 列宽
ALTER TABLE user_pic_info ALTER COLUMN pic_name VARCHAR(50) NOT NULL;
GO

-- 扩大联系人图片信息表 pic_name 列宽
ALTER TABLE contact_pic_info ALTER COLUMN pic_name VARCHAR(50) NOT NULL;
GO

PRINT '列宽已修复：pic_name VARCHAR(10) → VARCHAR(50)';
GO
