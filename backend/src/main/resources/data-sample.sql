-- =============================================
-- 联系人管理系统 — 示例数据填充脚本
-- 数据库：SQL Server (ContactsDB)
-- 说明：运行前请先执行 schema.sql 建表
-- =============================================

USE ContactsDB;
GO

-- =============================================
-- 1. 测试用户
-- =============================================
IF NOT EXISTS (SELECT * FROM user_info WHERE user_id = 'admin')
BEGIN
    INSERT INTO user_info (user_id, user_password) VALUES ('admin', '123456');
END
IF NOT EXISTS (SELECT * FROM user_info WHERE user_id = 'user01')
BEGIN
    INSERT INTO user_info (user_id, user_password) VALUES ('user01', '123456');
END
GO

-- =============================================
-- 2. 用户头像
-- =============================================
IF NOT EXISTS (SELECT * FROM user_pic_info WHERE pic_id = 'UP001')
    INSERT INTO user_pic_info (pic_id, user_id, pic_name) VALUES ('UP001', 'admin', 'default.png');
IF NOT EXISTS (SELECT * FROM user_pic_info WHERE pic_id = 'UP002')
    INSERT INTO user_pic_info (pic_id, user_id, pic_name) VALUES ('UP002', 'user01', 'default.png');
GO

-- =============================================
-- 3. 联系人数据（admin 用户，共 20 条）
--    ct_delete: 0=正常  1=黑名单
--    ct_favorite: 0=否  1=收藏
-- =============================================

-- ----- 正常联系人（15 条） -----
IF NOT EXISTS (SELECT * FROM contact_info WHERE ct_id = 'CT001')
    INSERT INTO contact_info (ct_id, user_id, ct_name, ct_ad, ct_yb, ct_qq, ct_wx, ct_em, ct_mf, ct_birth, ct_phone, ct_delete, ct_favorite)
    VALUES ('CT001', 'admin', N'张伟', N'北京市朝阳区建国路88号', '100022', '1234567890', 'zhangwei_wx', 'zhangwei@qq.com', N'男', '1990-03-15', '13800138001', 0, 1);

IF NOT EXISTS (SELECT * FROM contact_info WHERE ct_id = 'CT002')
    INSERT INTO contact_info (ct_id, user_id, ct_name, ct_ad, ct_yb, ct_qq, ct_wx, ct_em, ct_mf, ct_birth, ct_phone, ct_delete, ct_favorite)
    VALUES ('CT002', 'admin', N'李娜', N'上海市浦东新区陆家嘴环路100号', '200120', '2345678901', 'lina_sh', 'lina@163.com', N'女', '1992-07-22', '13900139002', 0, 1);

IF NOT EXISTS (SELECT * FROM contact_info WHERE ct_id = 'CT003')
    INSERT INTO contact_info (ct_id, user_id, ct_name, ct_ad, ct_yb, ct_qq, ct_wx, ct_em, ct_mf, ct_birth, ct_phone, ct_delete, ct_favorite)
    VALUES ('CT003', 'admin', N'王强', N'广州市天河区天河路385号', '510620', '3456789012', 'wangqianggz', 'wangqiang@qq.com', N'男', '1988-11-08', '13700137003', 0, 0);

IF NOT EXISTS (SELECT * FROM contact_info WHERE ct_id = 'CT004')
    INSERT INTO contact_info (ct_id, user_id, ct_name, ct_ad, ct_yb, ct_qq, ct_wx, ct_em, ct_mf, ct_birth, ct_phone, ct_delete, ct_favorite)
    VALUES ('CT004', 'admin', N'赵敏', N'深圳市南山区科技园南路12号', '518057', '4567890123', 'zhaomin_sz', 'zhaomin@126.com', N'女', '1995-01-30', '13600136004', 0, 1);

IF NOT EXISTS (SELECT * FROM contact_info WHERE ct_id = 'CT005')
    INSERT INTO contact_info (ct_id, user_id, ct_name, ct_ad, ct_yb, ct_qq, ct_wx, ct_em, ct_mf, ct_birth, ct_phone, ct_delete, ct_favorite)
    VALUES ('CT005', 'admin', N'孙涛', N'杭州市西湖区文三路478号', '310012', '5678901234', 'suntao_hz', 'suntao@qq.com', N'男', '1993-06-18', '13500135005', 0, 0);

IF NOT EXISTS (SELECT * FROM contact_info WHERE ct_id = 'CT006')
    INSERT INTO contact_info (ct_id, user_id, ct_name, ct_ad, ct_yb, ct_qq, ct_wx, ct_em, ct_mf, ct_birth, ct_phone, ct_delete, ct_favorite)
    VALUES ('CT006', 'admin', N'周杰', N'成都市武侯区人民南路四段11号', '610041', '6789012345', 'zhoujie_cd', 'zhoujie@gmail.com', N'男', '1987-09-02', '13400134006', 0, 0);

IF NOT EXISTS (SELECT * FROM contact_info WHERE ct_id = 'CT007')
    INSERT INTO contact_info (ct_id, user_id, ct_name, ct_ad, ct_yb, ct_qq, ct_wx, ct_em, ct_mf, ct_birth, ct_phone, ct_delete, ct_favorite)
    VALUES ('CT007', 'admin', N'吴芳', N'南京市鼓楼区汉中路120号', '210029', '7890123456', 'wufang_nj', 'wufang@163.com', N'女', '1994-04-25', '13300133007', 0, 0);

IF NOT EXISTS (SELECT * FROM contact_info WHERE ct_id = 'CT008')
    INSERT INTO contact_info (ct_id, user_id, ct_name, ct_ad, ct_yb, ct_qq, ct_wx, ct_em, ct_mf, ct_birth, ct_phone, ct_delete, ct_favorite)
    VALUES ('CT008', 'admin', N'郑丽', N'武汉市洪山区珞喻路1037号', '430074', '8901234567', 'zhengli_wh', 'zhengli@qq.com', N'女', '1991-12-10', '13200132008', 0, 1);

IF NOT EXISTS (SELECT * FROM contact_info WHERE ct_id = 'CT009')
    INSERT INTO contact_info (ct_id, user_id, ct_name, ct_ad, ct_yb, ct_qq, ct_wx, ct_em, ct_mf, ct_birth, ct_phone, ct_delete, ct_favorite)
    VALUES ('CT009', 'admin', N'冯刚', N'重庆市渝中区解放碑步行街8号', '400010', '9012345678', 'fenggang_cq', 'fenggang@126.com', N'男', '1989-08-14', '13100131009', 0, 0);

IF NOT EXISTS (SELECT * FROM contact_info WHERE ct_id = 'CT010')
    INSERT INTO contact_info (ct_id, user_id, ct_name, ct_ad, ct_yb, ct_qq, ct_wx, ct_em, ct_mf, ct_birth, ct_phone, ct_delete, ct_favorite)
    VALUES ('CT010', 'admin', N'陈雪', N'西安市雁塔区长安南路199号', '710061', '0123456789', 'chenxue_xa', 'chenxue@qq.com', N'女', '1996-02-28', '13000130010', 0, 0);

IF NOT EXISTS (SELECT * FROM contact_info WHERE ct_id = 'CT011')
    INSERT INTO contact_info (ct_id, user_id, ct_name, ct_ad, ct_yb, ct_qq, ct_wx, ct_em, ct_mf, ct_birth, ct_phone, ct_delete, ct_favorite)
    VALUES ('CT011', 'admin', N'褚磊', N'长沙市岳麓区麓山南路932号', '410083', '1122334455', 'chulei_cs', 'chulei@163.com', N'男', '1986-05-07', '13900139011', 0, 0);

IF NOT EXISTS (SELECT * FROM contact_info WHERE ct_id = 'CT012')
    INSERT INTO contact_info (ct_id, user_id, ct_name, ct_ad, ct_yb, ct_qq, ct_wx, ct_em, ct_mf, ct_birth, ct_phone, ct_delete, ct_favorite)
    VALUES ('CT012', 'admin', N'卫兰', N'苏州市姑苏区干将东路178号', '215005', '2233445566', 'weilan_sz', 'weilan@qq.com', N'女', '1993-10-19', '13800138012', 0, 0);

IF NOT EXISTS (SELECT * FROM contact_info WHERE ct_id = 'CT013')
    INSERT INTO contact_info (ct_id, user_id, ct_name, ct_ad, ct_yb, ct_qq, ct_wx, ct_em, ct_mf, ct_birth, ct_phone, ct_delete, ct_favorite)
    VALUES ('CT013', 'admin', N'蒋明', N'天津市和平区南京路108号', '300041', '3344556677', 'jiangmingtj', 'jiangming@126.com', N'男', '1990-07-03', '13700137013', 0, 0);

IF NOT EXISTS (SELECT * FROM contact_info WHERE ct_id = 'CT014')
    INSERT INTO contact_info (ct_id, user_id, ct_name, ct_ad, ct_yb, ct_qq, ct_wx, ct_em, ct_mf, ct_birth, ct_phone, ct_delete, ct_favorite)
    VALUES ('CT014', 'admin', N'沈洁', N'青岛市市南区香港中路10号', '266071', '4455667788', 'shenjie_qd', 'shenjie@qq.com', N'女', '1994-09-16', '13600136014', 0, 1);

IF NOT EXISTS (SELECT * FROM contact_info WHERE ct_id = 'CT015')
    INSERT INTO contact_info (ct_id, user_id, ct_name, ct_ad, ct_yb, ct_qq, ct_wx, ct_em, ct_mf, ct_birth, ct_phone, ct_delete, ct_favorite)
    VALUES ('CT015', 'admin', N'韩冰', N'大连市中山区人民路55号', '116001', '5566778899', 'hanbing_dl', 'hanbing@163.com', N'女', '1991-11-25', '13500135015', 0, 0);

-- ----- 黑名单联系人（5 条） -----
IF NOT EXISTS (SELECT * FROM contact_info WHERE ct_id = 'CT016')
    INSERT INTO contact_info (ct_id, user_id, ct_name, ct_ad, ct_yb, ct_qq, ct_wx, ct_em, ct_mf, ct_birth, ct_phone, ct_delete, ct_favorite)
    VALUES ('CT016', 'admin', N'杨洋', N'厦门市思明区湖滨南路99号', '361001', '6677889900', 'yangyang_xm', 'yangyang@qq.com', N'男', '1988-03-12', '13400134016', 1, 0);

IF NOT EXISTS (SELECT * FROM contact_info WHERE ct_id = 'CT017')
    INSERT INTO contact_info (ct_id, user_id, ct_name, ct_ad, ct_yb, ct_qq, ct_wx, ct_em, ct_mf, ct_birth, ct_phone, ct_delete, ct_favorite)
    VALUES ('CT017', 'admin', N'朱红', N'济南市历下区泉城路180号', '250011', '7788990011', 'zhuhong_jn', 'zhuhong@126.com', N'女', '1992-06-08', '13300133017', 1, 0);

IF NOT EXISTS (SELECT * FROM contact_info WHERE ct_id = 'CT018')
    INSERT INTO contact_info (ct_id, user_id, ct_name, ct_ad, ct_yb, ct_qq, ct_wx, ct_em, ct_mf, ct_birth, ct_phone, ct_delete, ct_favorite)
    VALUES ('CT018', 'admin', N'秦风', N'合肥市蜀山区长江西路130号', '230031', '8899001122', 'qinfeng_hf', 'qinfeng@qq.com', N'男', '1987-01-20', '13200132018', 1, 0);

IF NOT EXISTS (SELECT * FROM contact_info WHERE ct_id = 'CT019')
    INSERT INTO contact_info (ct_id, user_id, ct_name, ct_ad, ct_yb, ct_qq, ct_wx, ct_em, ct_mf, ct_birth, ct_phone, ct_delete, ct_favorite)
    VALUES ('CT019', 'admin', N'许晴', N'福州市鼓楼区五四路75号', '350001', '9900112233', 'xuqing_fz', 'xuqing@163.com', N'女', '1995-08-30', '13100131019', 1, 0);

IF NOT EXISTS (SELECT * FROM contact_info WHERE ct_id = 'CT020')
    INSERT INTO contact_info (ct_id, user_id, ct_name, ct_ad, ct_yb, ct_qq, ct_wx, ct_em, ct_mf, ct_birth, ct_phone, ct_delete, ct_favorite)
    VALUES ('CT020', 'admin', N'何勇', N'郑州市金水区花园路66号', '450003', '0011223344', 'heyong_zz', 'heyong@126.com', N'男', '1989-04-17', '13000130020', 1, 0);
GO

-- =============================================
-- 4. 联系人头像
-- =============================================
INSERT INTO contact_pic_info (pic_id, ct_id, pic_name)
SELECT 'CP' + RIGHT('000' + CAST(ROW_NUMBER() OVER (ORDER BY ct_id) AS VARCHAR), 2), ct_id, 'default.png'
FROM contact_info
WHERE NOT EXISTS (SELECT 1 FROM contact_pic_info WHERE contact_pic_info.ct_id = contact_info.ct_id);
GO

-- =============================================
-- 5. 事项提醒（联系人的待办事项）
--    matter_delete: 0=进行中  1=已删除  2=已完成
-- =============================================

-- 张伟的事项
IF NOT EXISTS (SELECT * FROM matter_info WHERE matter_id = 'M001')
    INSERT INTO matter_info (matter_id, ct_id, matter_time, matter, matter_delete)
    VALUES ('M001', 'CT001', '2026-06-20 10:00:00', N'与张伟开会讨论项目需求', 0);
IF NOT EXISTS (SELECT * FROM matter_info WHERE matter_id = 'M002')
    INSERT INTO matter_info (matter_id, ct_id, matter_time, matter, matter_delete)
    VALUES ('M002', 'CT001', '2026-06-25 14:30:00', N'发送技术方案给张伟', 0);
IF NOT EXISTS (SELECT * FROM matter_info WHERE matter_id = 'M003')
    INSERT INTO matter_info (matter_id, ct_id, matter_time, matter, matter_delete)
    VALUES ('M003', 'CT001', '2026-05-10 09:00:00', N'张伟入职欢迎会', 2);

-- 李娜的事项
IF NOT EXISTS (SELECT * FROM matter_info WHERE matter_id = 'M004')
    INSERT INTO matter_info (matter_id, ct_id, matter_time, matter, matter_delete)
    VALUES ('M004', 'CT002', '2026-06-18 11:00:00', N'与李娜确认合同细节', 0);
IF NOT EXISTS (SELECT * FROM matter_info WHERE matter_id = 'M005')
    INSERT INTO matter_info (matter_id, ct_id, matter_time, matter, matter_delete)
    VALUES ('M005', 'CT002', '2026-07-01 15:00:00', N'李娜生日准备礼物', 0);

-- 王强的事项
IF NOT EXISTS (SELECT * FROM matter_info WHERE matter_id = 'M006')
    INSERT INTO matter_info (matter_id, ct_id, matter_time, matter, matter_delete)
    VALUES ('M006', 'CT003', '2026-06-22 08:30:00', N'与王强一起拜访客户', 0);
IF NOT EXISTS (SELECT * FROM matter_info WHERE matter_id = 'M007')
    INSERT INTO matter_info (matter_id, ct_id, matter_time, matter, matter_delete)
    VALUES ('M007', 'CT003', '2026-05-20 16:00:00', N'王强项目验收', 2);

-- 赵敏的事项
IF NOT EXISTS (SELECT * FROM matter_info WHERE matter_id = 'M008')
    INSERT INTO matter_info (matter_id, ct_id, matter_time, matter, matter_delete)
    VALUES ('M008', 'CT004', '2026-06-28 13:00:00', N'与赵敏午餐会议', 0);

-- 孙涛的事项
IF NOT EXISTS (SELECT * FROM matter_info WHERE matter_id = 'M009')
    INSERT INTO matter_info (matter_id, ct_id, matter_time, matter, matter_delete)
    VALUES ('M009', 'CT005', '2026-06-19 09:30:00', N'孙涛产品演示', 0);
IF NOT EXISTS (SELECT * FROM matter_info WHERE matter_id = 'M010')
    INSERT INTO matter_info (matter_id, ct_id, matter_time, matter, matter_delete)
    VALUES ('M010', 'CT005', '2026-05-28 10:00:00', N'孙涛需求调研（已取消）', 1);

-- 郑丽的事项
IF NOT EXISTS (SELECT * FROM matter_info WHERE matter_id = 'M011')
    INSERT INTO matter_info (matter_id, ct_id, matter_time, matter, matter_delete)
    VALUES ('M011', 'CT008', '2026-06-15 17:00:00', N'郑丽项目周报提交', 0);
IF NOT EXISTS (SELECT * FROM matter_info WHERE matter_id = 'M012')
    INSERT INTO matter_info (matter_id, ct_id, matter_time, matter, matter_delete)
    VALUES ('M012', 'CT008', '2026-07-05 09:00:00', N'郑丽季度评审', 0);

-- 沈洁的事项
IF NOT EXISTS (SELECT * FROM matter_info WHERE matter_id = 'M013')
    INSERT INTO matter_info (matter_id, ct_id, matter_time, matter, matter_delete)
    VALUES ('M013', 'CT014', '2026-06-16 14:00:00', N'沈洁接口联调', 0);

-- 陈雪的事项
IF NOT EXISTS (SELECT * FROM matter_info WHERE matter_id = 'M014')
    INSERT INTO matter_info (matter_id, ct_id, matter_time, matter, matter_delete)
    VALUES ('M014', 'CT010', '2026-06-30 10:30:00', N'陈雪培训安排', 0);
IF NOT EXISTS (SELECT * FROM matter_info WHERE matter_id = 'M015')
    INSERT INTO matter_info (matter_id, ct_id, matter_time, matter, matter_delete)
    VALUES ('M015', 'CT010', '2026-06-08 15:00:00', N'陈雪入职资料整理', 2);

-- 周杰的事项
IF NOT EXISTS (SELECT * FROM matter_info WHERE matter_id = 'M016')
    INSERT INTO matter_info (matter_id, ct_id, matter_time, matter, matter_delete)
    VALUES ('M016', 'CT006', '2026-06-17 08:00:00', N'周杰出差审批', 0);

-- 冯刚的事项
IF NOT EXISTS (SELECT * FROM matter_info WHERE matter_id = 'M017')
    INSERT INTO matter_info (matter_id, ct_id, matter_time, matter, matter_delete)
    VALUES ('M017', 'CT009', '2026-07-10 16:00:00', N'冯刚项目总结会', 0);
GO

-- =============================================
-- 6. 用户个性化设置预设（主题 + 天气）
-- =============================================
IF NOT EXISTS (SELECT * FROM user_settings WHERE user_id = 'admin')
BEGIN
    INSERT INTO user_settings (user_id, settings_json) VALUES ('admin', N'{
  "theme": {
    "accentColor": "#7c3aed",
    "acrylicBlur": 28,
    "acrylicOpacity": 0.7,
    "acrylicBgImage": "",
    "colorMode": "colorful",
    "themeMode": "liquidGlass",
    "darkMode": false,
    "darkModeAuto": false,
    "darkModeStart": "20:00",
    "darkModeEnd": "06:00",
    "wallpaper": "",
    "wallpaperMode": "default",
    "liquidGlassBlurLevel": "auto"
  },
  "weather": {
    "savedCities": [],
    "activeCityIndex": -1
  }
}');
END

IF NOT EXISTS (SELECT * FROM user_settings WHERE user_id = 'user01')
BEGIN
    INSERT INTO user_settings (user_id, settings_json) VALUES ('user01', N'{
  "theme": {
    "accentColor": "#16a34a",
    "acrylicBlur": 24,
    "acrylicOpacity": 0.65,
    "acrylicBgImage": "",
    "colorMode": "colorful",
    "themeMode": "metro",
    "darkMode": false,
    "darkModeAuto": false,
    "darkModeStart": "20:00",
    "darkModeEnd": "06:00",
    "wallpaper": "",
    "wallpaperMode": "default",
    "liquidGlassBlurLevel": "auto"
  },
  "weather": {
    "savedCities": [],
    "activeCityIndex": -1
  }
}');
END
GO

-- =============================================
-- 7. 联系人分组（预设分组 + 联系人-分组关联）
-- =============================================

-- 预设分组
IF NOT EXISTS (SELECT * FROM group_info WHERE group_id = 'G001')
    INSERT INTO group_info (group_id, user_id, group_name, group_color) VALUES ('G001', 'admin', N'家庭', '#E91E63');
IF NOT EXISTS (SELECT * FROM group_info WHERE group_id = 'G002')
    INSERT INTO group_info (group_id, user_id, group_name, group_color) VALUES ('G002', 'admin', N'朋友', '#2196F3');
IF NOT EXISTS (SELECT * FROM group_info WHERE group_id = 'G003')
    INSERT INTO group_info (group_id, user_id, group_name, group_color) VALUES ('G003', 'admin', N'同事', '#4CAF50');
IF NOT EXISTS (SELECT * FROM group_info WHERE group_id = 'G004')
    INSERT INTO group_info (group_id, user_id, group_name, group_color) VALUES ('G004', 'admin', N'同学', '#FF9800');
IF NOT EXISTS (SELECT * FROM group_info WHERE group_id = 'G005')
    INSERT INTO group_info (group_id, user_id, group_name, group_color) VALUES ('G005', 'admin', N'客户', '#9C27B0');
GO

-- 联系人-分组关联（admin 用户的正常联系人分配分组）
-- 张伟(CT001) → 同事 + 朋友
IF NOT EXISTS (SELECT * FROM contact_group WHERE ct_id = 'CT001' AND group_id = 'G003')
    INSERT INTO contact_group (ct_id, group_id) VALUES ('CT001', 'G003');
IF NOT EXISTS (SELECT * FROM contact_group WHERE ct_id = 'CT001' AND group_id = 'G002')
    INSERT INTO contact_group (ct_id, group_id) VALUES ('CT001', 'G002');

-- 李娜(CT002) → 同事 + 客户
IF NOT EXISTS (SELECT * FROM contact_group WHERE ct_id = 'CT002' AND group_id = 'G003')
    INSERT INTO contact_group (ct_id, group_id) VALUES ('CT002', 'G003');
IF NOT EXISTS (SELECT * FROM contact_group WHERE ct_id = 'CT002' AND group_id = 'G005')
    INSERT INTO contact_group (ct_id, group_id) VALUES ('CT002', 'G005');

-- 王强(CT003) → 同事
IF NOT EXISTS (SELECT * FROM contact_group WHERE ct_id = 'CT003' AND group_id = 'G003')
    INSERT INTO contact_group (ct_id, group_id) VALUES ('CT003', 'G003');

-- 赵敏(CT004) → 同学 + 朋友
IF NOT EXISTS (SELECT * FROM contact_group WHERE ct_id = 'CT004' AND group_id = 'G004')
    INSERT INTO contact_group (ct_id, group_id) VALUES ('CT004', 'G004');
IF NOT EXISTS (SELECT * FROM contact_group WHERE ct_id = 'CT004' AND group_id = 'G002')
    INSERT INTO contact_group (ct_id, group_id) VALUES ('CT004', 'G002');

-- 孙涛(CT005) → 同事
IF NOT EXISTS (SELECT * FROM contact_group WHERE ct_id = 'CT005' AND group_id = 'G003')
    INSERT INTO contact_group (ct_id, group_id) VALUES ('CT005', 'G003');

-- 周杰(CT006) → 朋友
IF NOT EXISTS (SELECT * FROM contact_group WHERE ct_id = 'CT006' AND group_id = 'G002')
    INSERT INTO contact_group (ct_id, group_id) VALUES ('CT006', 'G002');

-- 吴芳(CT007) → 家庭
IF NOT EXISTS (SELECT * FROM contact_group WHERE ct_id = 'CT007' AND group_id = 'G001')
    INSERT INTO contact_group (ct_id, group_id) VALUES ('CT007', 'G001');

-- 郑丽(CT008) → 同事 + 朋友
IF NOT EXISTS (SELECT * FROM contact_group WHERE ct_id = 'CT008' AND group_id = 'G003')
    INSERT INTO contact_group (ct_id, group_id) VALUES ('CT008', 'G003');
IF NOT EXISTS (SELECT * FROM contact_group WHERE ct_id = 'CT008' AND group_id = 'G002')
    INSERT INTO contact_group (ct_id, group_id) VALUES ('CT008', 'G002');

-- 冯刚(CT009) → 客户
IF NOT EXISTS (SELECT * FROM contact_group WHERE ct_id = 'CT009' AND group_id = 'G005')
    INSERT INTO contact_group (ct_id, group_id) VALUES ('CT009', 'G005');

-- 陈雪(CT010) → 同学
IF NOT EXISTS (SELECT * FROM contact_group WHERE ct_id = 'CT010' AND group_id = 'G004')
    INSERT INTO contact_group (ct_id, group_id) VALUES ('CT010', 'G004');

-- 褚磊(CT011) → 同事
IF NOT EXISTS (SELECT * FROM contact_group WHERE ct_id = 'CT011' AND group_id = 'G003')
    INSERT INTO contact_group (ct_id, group_id) VALUES ('CT011', 'G003');

-- 卫兰(CT012) → 朋友
IF NOT EXISTS (SELECT * FROM contact_group WHERE ct_id = 'CT012' AND group_id = 'G002')
    INSERT INTO contact_group (ct_id, group_id) VALUES ('CT012', 'G002');

-- 蒋明(CT013) → 客户 + 同事
IF NOT EXISTS (SELECT * FROM contact_group WHERE ct_id = 'CT013' AND group_id = 'G005')
    INSERT INTO contact_group (ct_id, group_id) VALUES ('CT013', 'G005');
IF NOT EXISTS (SELECT * FROM contact_group WHERE ct_id = 'CT013' AND group_id = 'G003')
    INSERT INTO contact_group (ct_id, group_id) VALUES ('CT013', 'G003');

-- 沈洁(CT014) → 家庭
IF NOT EXISTS (SELECT * FROM contact_group WHERE ct_id = 'CT014' AND group_id = 'G001')
    INSERT INTO contact_group (ct_id, group_id) VALUES ('CT014', 'G001');

-- 韩冰(CT015) → 同学
IF NOT EXISTS (SELECT * FROM contact_group WHERE ct_id = 'CT015' AND group_id = 'G004')
    INSERT INTO contact_group (ct_id, group_id) VALUES ('CT015', 'G004');
GO

-- =============================================
-- 完成提示
-- =============================================
PRINT '>>> 示例数据填充完毕！'
PRINT '    - 用户: 2 个 (admin / user01, 密码均为 123456)'
PRINT '    - 联系人: 20 个 (15 正常 + 5 黑名单)'
PRINT '    - 事项提醒: 17 条 (含已办、已取消)'
PRINT '    - 个性化设置: 2 套 (admin=液态玻璃紫, user01=Metro翠绿)'
PRINT '    - 分组: 5 个 (家庭/朋友/同事/同学/客户)'
GO
