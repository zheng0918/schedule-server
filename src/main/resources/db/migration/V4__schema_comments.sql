-- 为现存业务表 / 列追加 PostgreSQL COMMENT，方便直接连库的运维 / DBA 读懂结构。
-- 注意：本迁移仅 COMMENT，无 DDL 变更，幂等可重跑（PG 的 COMMENT ON 会直接覆盖）。
-- 不要修改 V1 / V2 / V3 已有迁移，否则 Flyway checksum 校验会失败。

-- ============== app_user：应用用户表 ==============
COMMENT ON TABLE  app_user IS '应用用户。来源于微信小程序 jscode2session 的 openid，所有业务数据按 user_id 隔离。';
COMMENT ON COLUMN app_user.id         IS '主键，BIGSERIAL 自增。';
COMMENT ON COLUMN app_user.openid     IS '微信小程序用户唯一标识（当前 appid 维度），登录时按此查/建。';
COMMENT ON COLUMN app_user.unionid    IS '微信开放平台联合 ID，未配置开放平台时为 NULL。';
COMMENT ON COLUMN app_user.nickname   IS '昵称，来自 wx.getUserProfile，新用户首次登录可由前端传入。';
COMMENT ON COLUMN app_user.avatar_url IS '头像 URL（微信返回的临时地址，可能变化）。';
COMMENT ON COLUMN app_user.phone      IS '手机号，当前未启用授权流程，留字段位。';
COMMENT ON COLUMN app_user.created_at IS '创建时间，默认 NOW()。';
COMMENT ON COLUMN app_user.updated_at IS '更新时间，默认 NOW()。';

-- ============== campus：校区表 ==============
COMMENT ON TABLE  campus IS '老师维度的"上课地点"。删除前需校验下方无班级；同用户下 name 唯一。';
COMMENT ON COLUMN campus.id         IS '主键，BIGSERIAL 自增。';
COMMENT ON COLUMN campus.user_id    IS '所属用户 ID，外键 app_user.id，必填。';
COMMENT ON COLUMN campus.name       IS '校区名，同 user_id 下唯一。';
COMMENT ON COLUMN campus.address    IS '校区地址（可选）。';
COMMENT ON COLUMN campus.remark     IS '校区备注（可选）。';
COMMENT ON COLUMN campus.created_at IS '创建时间，默认 NOW()。';

-- ============== klass：班级表 ==============
-- 表名用 klass 而非 class，避免与多种 ORM / 语言的关键字冲突。
COMMENT ON TABLE  klass IS '班级（隶属校区，承载计费规则）。删除前需校验下方无课表；同用户下 name 唯一。';
COMMENT ON COLUMN klass.id         IS '主键，BIGSERIAL 自增。';
COMMENT ON COLUMN klass.user_id    IS '所属用户 ID，外键 app_user.id。';
COMMENT ON COLUMN klass.campus_id  IS '所属校区 ID，外键 campus.id。';
COMMENT ON COLUMN klass.name       IS '班级名，同 user_id 下唯一。';
COMMENT ON COLUMN klass.fee_mode   IS '计费模式：PER_SESSION 按次 / PER_HOUR 按小时。';
COMMENT ON COLUMN klass.fee_amount IS '单价金额，DECIMAL(10,2)，非负。';
COMMENT ON COLUMN klass.color_tag  IS '颜色标签（前端日历色块，约定 purple/blue/orange/green/red 等）。';
COMMENT ON COLUMN klass.created_at IS '创建时间，默认 NOW()。';

-- ============== schedule：课表 ==============
COMMENT ON TABLE  schedule IS '某节具体的课。source 区分手工与 AI 来源，AI 撤销时按 source 全量回滚。';
COMMENT ON COLUMN schedule.id          IS '主键，BIGSERIAL 自增。';
COMMENT ON COLUMN schedule.user_id     IS '所属用户 ID，外键 app_user.id。';
COMMENT ON COLUMN schedule.klass_id    IS '所属班级 ID，外键 klass.id，反查校区。';
COMMENT ON COLUMN schedule.course_date IS '上课日期。';
COMMENT ON COLUMN schedule.start_time  IS '开始时间。';
COMMENT ON COLUMN schedule.end_time    IS '结束时间，必须晚于 start_time（CHECK 约束 chk_time_order）。';
COMMENT ON COLUMN schedule.note        IS '备注（可选）。';
COMMENT ON COLUMN schedule.source      IS '来源：MANUAL 手工 / AI 解析。CHECK 约束限定。';
COMMENT ON COLUMN schedule.created_at  IS '创建时间，默认 NOW()。';

-- ============== notify_subscription：订阅消息配额 ==============
COMMENT ON TABLE  notify_subscription IS '微信"一次性订阅"配额。前端每次同意订阅后调 /api/notify/subscribe 累加；夜间任务发送时 -1。';
COMMENT ON COLUMN notify_subscription.id          IS '主键，BIGSERIAL 自增。';
COMMENT ON COLUMN notify_subscription.user_id     IS '所属用户 ID，外键 app_user.id。';
COMMENT ON COLUMN notify_subscription.template_id IS '微信订阅消息模板 ID（同 user_id 下唯一）。';
COMMENT ON COLUMN notify_subscription.quota       IS '剩余可发条数。发送成功后 -1；用户拒收/模板失效会被强制清 0。';
COMMENT ON COLUMN notify_subscription.created_at  IS '创建时间，默认 NOW()。';
COMMENT ON COLUMN notify_subscription.updated_at  IS '更新时间，upsert 时由 SQL SET NOW()。';
