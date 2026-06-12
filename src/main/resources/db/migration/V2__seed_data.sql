-- 测试种子数据：仅供调试用，可通过 Flyway 自动迁移加载。
-- 包含 2 个测试用户、各自的校区 / 班级 / 课表 / 订阅配额。
-- openid 前缀 "demo_" 与 AuthServiceImpl 的 demo 登录保持一致，便于本地体验。

INSERT INTO app_user (id, openid, unionid, nickname, avatar_url, phone) VALUES
  (1001, 'demo_alice_openid', NULL, '李老师',  '', '13800000001'),
  (1002, 'demo_bob_openid',   NULL, '王老师',  '', '13800000002');

SELECT setval('app_user_id_seq', (SELECT MAX(id) FROM app_user));

INSERT INTO campus (id, user_id, name, address, remark) VALUES
  (2001, 1001, '春熙校区', '成都市锦江区春熙路 1 号',     '主校区'),
  (2002, 1001, '老校区',   '成都市青羊区蜀都大道 88 号',  '历史校区'),
  (2003, 1002, '高新校区', '成都市高新区天府大道 999 号', NULL);

SELECT setval('campus_id_seq', (SELECT MAX(id) FROM campus));

INSERT INTO klass (id, user_id, campus_id, name, fee_mode, fee_amount, color_tag) VALUES
  (3001, 1001, 2001, '钢琴初级班',  'PER_SESSION', 200.00, 'purple'),
  (3002, 1001, 2001, '钢琴中级班',  'PER_HOUR',    150.00, 'blue'),
  (3003, 1001, 2002, '吉他兴趣班',  'PER_SESSION', 180.00, 'orange'),
  (3004, 1002, 2003, '声乐基础班',  'PER_SESSION', 220.00, 'green');

SELECT setval('klass_id_seq', (SELECT MAX(id) FROM klass));

INSERT INTO schedule (id, user_id, klass_id, course_date, start_time, end_time, note, source) VALUES
  (4001, 1001, 3001, CURRENT_DATE,                '09:00', '10:30', '试听课',     'MANUAL'),
  (4002, 1001, 3001, CURRENT_DATE + INTERVAL '2 day', '09:00', '10:30', NULL,         'MANUAL'),
  (4003, 1001, 3002, CURRENT_DATE + INTERVAL '1 day', '14:00', '15:30', '正课',       'MANUAL'),
  (4004, 1001, 3003, CURRENT_DATE + INTERVAL '3 day', '16:00', '17:30', NULL,         'AI'),
  (4005, 1001, 3001, CURRENT_DATE - INTERVAL '7 day', '09:00', '10:30', '上周已上',   'MANUAL'),
  (4006, 1002, 3004, CURRENT_DATE,                '10:00', '11:00', NULL,         'MANUAL');

SELECT setval('schedule_id_seq', (SELECT MAX(id) FROM schedule));

INSERT INTO notify_subscription (id, user_id, template_id, quota) VALUES
  (5001, 1001, 'tpl_demo_course_remind_001', 5),
  (5002, 1002, 'tpl_demo_course_remind_001', 3);

SELECT setval('notify_subscription_id_seq', (SELECT MAX(id) FROM notify_subscription));
