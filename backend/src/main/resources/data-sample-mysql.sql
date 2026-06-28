-- =============================================
-- 联系人管理系统 — 示例数据填充脚本
-- 数据库：MySQL (ContactsDB)
-- 说明：运行前请先执行 schema-mysql.sql 建表
-- =============================================

USE ContactsDB;

-- =============================================
-- 1. 测试用户
-- =============================================
INSERT IGNORE INTO user_info (user_id, user_password) VALUES ('admin', '123456');
INSERT IGNORE INTO user_info (user_id, user_password) VALUES ('user01', '123456');

-- =============================================
-- 2. 用户头像
-- =============================================
INSERT IGNORE INTO user_pic_info (pic_id, user_id, pic_name) VALUES ('UP001', 'admin', 'default.png');
INSERT IGNORE INTO user_pic_info (pic_id, user_id, pic_name) VALUES ('UP002', 'user01', 'default.png');

-- =============================================
-- 3. 联系人数据（admin 用户，共 20 条）
--    ct_delete: 0=正常  1=黑名单
--    ct_favorite: 0=否  1=收藏
-- =============================================

-- ----- 正常联系人（15 条） -----
INSERT IGNORE INTO contact_info (ct_id, user_id, ct_name, ct_ad, ct_yb, ct_qq, ct_wx, ct_em, ct_mf, ct_birth, ct_phone, ct_delete, ct_favorite)
VALUES ('CT001', 'admin', '张伟', '北京市朝阳区建国路88号', '100022', '1234567890', 'zhangwei_wx', 'zhangwei@qq.com', '男', '1990-03-15', '13800138001', 0, 1);

INSERT IGNORE INTO contact_info (ct_id, user_id, ct_name, ct_ad, ct_yb, ct_qq, ct_wx, ct_em, ct_mf, ct_birth, ct_phone, ct_delete, ct_favorite)
VALUES ('CT002', 'admin', '李娜', '上海市浦东新区陆家嘴环路100号', '200120', '2345678901', 'lina_sh', 'lina@163.com', '女', '1992-07-22', '13900139002', 0, 1);

INSERT IGNORE INTO contact_info (ct_id, user_id, ct_name, ct_ad, ct_yb, ct_qq, ct_wx, ct_em, ct_mf, ct_birth, ct_phone, ct_delete, ct_favorite)
VALUES ('CT003', 'admin', '王强', '广州市天河区天河路385号', '510620', '3456789012', 'wangqianggz', 'wangqiang@qq.com', '男', '1988-11-08', '13700137003', 0, 0);

INSERT IGNORE INTO contact_info (ct_id, user_id, ct_name, ct_ad, ct_yb, ct_qq, ct_wx, ct_em, ct_mf, ct_birth, ct_phone, ct_delete, ct_favorite)
VALUES ('CT004', 'admin', '赵敏', '深圳市南山区科技园南路12号', '518057', '4567890123', 'zhaomin_sz', 'zhaomin@126.com', '女', '1995-01-30', '13600136004', 0, 1);

INSERT IGNORE INTO contact_info (ct_id, user_id, ct_name, ct_ad, ct_yb, ct_qq, ct_wx, ct_em, ct_mf, ct_birth, ct_phone, ct_delete, ct_favorite)
VALUES ('CT005', 'admin', '孙涛', '杭州市西湖区文三路478号', '310012', '5678901234', 'suntao_hz', 'suntao@qq.com', '男', '1993-06-18', '13500135005', 0, 0);

INSERT IGNORE INTO contact_info (ct_id, user_id, ct_name, ct_ad, ct_yb, ct_qq, ct_wx, ct_em, ct_mf, ct_birth, ct_phone, ct_delete, ct_favorite)
VALUES ('CT006', 'admin', '周杰', '成都市武侯区人民南路四段11号', '610041', '6789012345', 'zhoujie_cd', 'zhoujie@gmail.com', '男', '1987-09-02', '13400134006', 0, 0);

INSERT IGNORE INTO contact_info (ct_id, user_id, ct_name, ct_ad, ct_yb, ct_qq, ct_wx, ct_em, ct_mf, ct_birth, ct_phone, ct_delete, ct_favorite)
VALUES ('CT007', 'admin', '吴芳', '南京市鼓楼区汉中路120号', '210029', '7890123456', 'wufang_nj', 'wufang@163.com', '女', '1994-04-25', '13300133007', 0, 0);

INSERT IGNORE INTO contact_info (ct_id, user_id, ct_name, ct_ad, ct_yb, ct_qq, ct_wx, ct_em, ct_mf, ct_birth, ct_phone, ct_delete, ct_favorite)
VALUES ('CT008', 'admin', '郑丽', '武汉市洪山区珞喻路1037号', '430074', '8901234567', 'zhengli_wh', 'zhengli@qq.com', '女', '1991-12-10', '13200132008', 0, 1);

INSERT IGNORE INTO contact_info (ct_id, user_id, ct_name, ct_ad, ct_yb, ct_qq, ct_wx, ct_em, ct_mf, ct_birth, ct_phone, ct_delete, ct_favorite)
VALUES ('CT009', 'admin', '冯刚', '重庆市渝中区解放碑步行街8号', '400010', '9012345678', 'fenggang_cq', 'fenggang@126.com', '男', '1989-08-14', '13100131009', 0, 0);

INSERT IGNORE INTO contact_info (ct_id, user_id, ct_name, ct_ad, ct_yb, ct_qq, ct_wx, ct_em, ct_mf, ct_birth, ct_phone, ct_delete, ct_favorite)
VALUES ('CT010', 'admin', '陈雪', '西安市雁塔区长安南路199号', '710061', '0123456789', 'chenxue_xa', 'chenxue@qq.com', '女', '1996-02-28', '13000130010', 0, 0);

INSERT IGNORE INTO contact_info (ct_id, user_id, ct_name, ct_ad, ct_yb, ct_qq, ct_wx, ct_em, ct_mf, ct_birth, ct_phone, ct_delete, ct_favorite)
VALUES ('CT011', 'admin', '褚磊', '长沙市岳麓区麓山南路932号', '410083', '1122334455', 'chulei_cs', 'chulei@163.com', '男', '1986-05-07', '13900139011', 0, 0);

INSERT IGNORE INTO contact_info (ct_id, user_id, ct_name, ct_ad, ct_yb, ct_qq, ct_wx, ct_em, ct_mf, ct_birth, ct_phone, ct_delete, ct_favorite)
VALUES ('CT012', 'admin', '卫兰', '苏州市姑苏区干将东路178号', '215005', '2233445566', 'weilan_sz', 'weilan@qq.com', '女', '1993-10-19', '13800138012', 0, 0);

INSERT IGNORE INTO contact_info (ct_id, user_id, ct_name, ct_ad, ct_yb, ct_qq, ct_wx, ct_em, ct_mf, ct_birth, ct_phone, ct_delete, ct_favorite)
VALUES ('CT013', 'admin', '蒋明', '天津市和平区南京路108号', '300041', '3344556677', 'jiangmingtj', 'jiangming@126.com', '男', '1990-07-03', '13700137013', 0, 0);

INSERT IGNORE INTO contact_info (ct_id, user_id, ct_name, ct_ad, ct_yb, ct_qq, ct_wx, ct_em, ct_mf, ct_birth, ct_phone, ct_delete, ct_favorite)
VALUES ('CT014', 'admin', '沈洁', '青岛市市南区香港中路10号', '266071', '4455667788', 'shenjie_qd', 'shenjie@qq.com', '女', '1994-09-16', '13600136014', 0, 1);

INSERT IGNORE INTO contact_info (ct_id, user_id, ct_name, ct_ad, ct_yb, ct_qq, ct_wx, ct_em, ct_mf, ct_birth, ct_phone, ct_delete, ct_favorite)
VALUES ('CT015', 'admin', '韩冰', '大连市中山区人民路55号', '116001', '5566778899', 'hanbing_dl', 'hanbing@163.com', '女', '1991-11-25', '13500135015', 0, 0);

-- ----- 黑名单联系人（5 条） -----
INSERT IGNORE INTO contact_info (ct_id, user_id, ct_name, ct_ad, ct_yb, ct_qq, ct_wx, ct_em, ct_mf, ct_birth, ct_phone, ct_delete, ct_favorite)
VALUES ('CT016', 'admin', '黄鹏', '福州市鼓楼区五一北路106号', '350001', '6677889900', 'huangpeng_fz', 'huangpeng@qq.com', '男', '1985-02-14', '18900189016', 1, 0);

INSERT IGNORE INTO contact_info (ct_id, user_id, ct_name, ct_ad, ct_yb, ct_qq, ct_wx, ct_em, ct_mf, ct_birth, ct_phone, ct_delete, ct_favorite)
VALUES ('CT017', 'admin', '唐雅', '合肥市蜀山区长江西路669号', '230088', '7788990011', 'tangya_hf', 'tangya@163.com', '女', '1992-08-30', '18800188017', 1, 0);

INSERT IGNORE INTO contact_info (ct_id, user_id, ct_name, ct_ad, ct_yb, ct_qq, ct_wx, ct_em, ct_mf, ct_birth, ct_phone, ct_delete, ct_favorite)
VALUES ('CT018', 'admin', '秦浩', '济南市历下区泉城路220号', '250011', '8899001122', 'qinhao_jn', 'qinhao@126.com', '男', '1987-12-05', '18700187018', 1, 0);

INSERT IGNORE INTO contact_info (ct_id, user_id, ct_name, ct_ad, ct_yb, ct_qq, ct_wx, ct_em, ct_mf, ct_birth, ct_phone, ct_delete, ct_favorite)
VALUES ('CT019', 'admin', '魏琳', '昆明市五华区东风西路66号', '650031', '9900112233', 'weilin_km', 'weilin@qq.com', '女', '1991-04-20', '18600186019', 1, 0);

INSERT IGNORE INTO contact_info (ct_id, user_id, ct_name, ct_ad, ct_yb, ct_qq, ct_wx, ct_em, ct_mf, ct_birth, ct_phone, ct_delete, ct_favorite)
VALUES ('CT020', 'admin', '古韵', '贵阳市南明区中华南路71号', '550002', '0011223344', 'guyun_gy', 'guyun@163.com', '女', '1993-09-12', '18500185020', 1, 0);

-- =============================================
-- 4. 联系人头像
-- =============================================
INSERT IGNORE INTO contact_pic_info (pic_id, ct_id, pic_name) VALUES ('CP001', 'CT001', 'default.png');
INSERT IGNORE INTO contact_pic_info (pic_id, ct_id, pic_name) VALUES ('CP002', 'CT002', 'default.png');
INSERT IGNORE INTO contact_pic_info (pic_id, ct_id, pic_name) VALUES ('CP003', 'CT004', 'default.png');
INSERT IGNORE INTO contact_pic_info (pic_id, ct_id, pic_name) VALUES ('CP004', 'CT008', 'default.png');
INSERT IGNORE INTO contact_pic_info (pic_id, ct_id, pic_name) VALUES ('CP005', 'CT014', 'default.png');

-- =============================================
-- 5. 事项数据
-- =============================================
INSERT IGNORE INTO matter_info (matter_id, ct_id, matter_time, matter, matter_delete)
VALUES ('M001', 'CT001', '2026-06-28 09:00:00', '与张伟讨论项目进度', 0);

INSERT IGNORE INTO matter_info (matter_id, ct_id, matter_time, matter, matter_delete)
VALUES ('M002', 'CT002', '2026-06-29 14:30:00', '和李娜开产品需求会', 0);

INSERT IGNORE INTO matter_info (matter_id, ct_id, matter_time, matter, matter_delete)
VALUES ('M003', 'CT004', '2026-07-01 10:00:00', '和赵敏做季度汇报', 0);

INSERT IGNORE INTO matter_info (matter_id, ct_id, matter_time, matter, matter_delete)
VALUES ('M004', 'CT001', '2026-07-05 16:00:00', '发送合同文件给张伟', 0);

INSERT IGNORE INTO matter_info (matter_id, ct_id, matter_time, matter, matter_delete)
VALUES ('M005', 'CT014', '2026-07-10 11:00:00', '和沈洁约午饭谈合作', 0);

INSERT IGNORE INTO matter_info (matter_id, ct_id, matter_time, matter, matter_delete)
VALUES ('M006', 'CT008', '2026-07-15 15:00:00', '和郑丽电话会议', 0);

INSERT IGNORE INTO matter_info (matter_id, ct_id, matter_time, matter, matter_delete)
VALUES ('M007', 'CT003', '2026-06-25 09:00:00', '与王强讨论技术方案', 2);

INSERT IGNORE INTO matter_info (matter_id, ct_id, matter_time, matter, matter_delete)
VALUES ('M008', 'CT005', '2026-06-20 13:00:00', '和孙涛敲定合同细节', 1);

-- =============================================
-- 6. 分组数据
-- =============================================
INSERT IGNORE INTO group_info (group_id, user_id, group_name, group_color)
VALUES ('G01', 'admin', '同事', '#0078D4');

INSERT IGNORE INTO group_info (group_id, user_id, group_name, group_color)
VALUES ('G02', 'admin', '家人', '#E81224');

INSERT IGNORE INTO group_info (group_id, user_id, group_name, group_color)
VALUES ('G03', 'admin', '朋友', '#107C10');

INSERT IGNORE INTO group_info (group_id, user_id, group_name, group_color)
VALUES ('G04', 'admin', '客户', '#FF8C00');

-- =============================================
-- 7. 联系人-分组关联
-- =============================================
INSERT IGNORE INTO contact_group (ct_id, group_id) VALUES ('CT001', 'G01');
INSERT IGNORE INTO contact_group (ct_id, group_id) VALUES ('CT002', 'G01');
INSERT IGNORE INTO contact_group (ct_id, group_id) VALUES ('CT003', 'G01');
INSERT IGNORE INTO contact_group (ct_id, group_id) VALUES ('CT004', 'G01');
INSERT IGNORE INTO contact_group (ct_id, group_id) VALUES ('CT005', 'G01');
INSERT IGNORE INTO contact_group (ct_id, group_id) VALUES ('CT008', 'G01');
INSERT IGNORE INTO contact_group (ct_id, group_id) VALUES ('CT014', 'G04');
INSERT IGNORE INTO contact_group (ct_id, group_id) VALUES ('CT015', 'G04');
