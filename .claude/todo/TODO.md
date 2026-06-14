# Schedule-Server 待办清单

> **维护说明：** 每完成一项，把对应 `- [ ]` 改成 `- [x]`，并在该项末尾追加 `**完成于：YYYY-MM-DD —— <一句话说明>**`。
> 新增待办时按下方分组追加，并补上递增的 ID（T01、T02…）。
>
> **最后更新：** 2026-06-13
> **当前进度：** 13 / 14 完成

---

## 🔴 等用户提供（凭证 / 决策）

> 阻塞类：不解决会影响核心功能；其它项也可能依赖。

- [x] ~~**T01 — 微信小程序 appid + secret**~~ **完成于：2026-06-13 —— 用户提供 `wx1e2b1db7d1ad2a39` / `9b880fa8258d41f71781f9f40b6bef93`，已写入 `application.yml`，登录走 jscode2session 真实流程。**

- [x] ~~**T02 — DeepSeek API Key**~~ **完成于：2026-06-13 —— 用户提供 `sk-3910cd1bb17a447fb477f54f36654d78`，已写入 `application.yml`，`AiServiceImpl.parse` 接入真实 chat completions 调用。**

- [x] ~~**T03 — 微信订阅消息模板 ID**~~ **完成于：2026-06-13 —— 用户提供模板 `oqga5L5tSyMm57XZL_zEWSglrqWjmc-arBrEedMj9ew`（字段 date4/thing1/thing10/thing2 = 日程时间/班级/地点/提醒内容），写入 `notify.reminder.template-id`。**

- [x] ~~**T04 — 生产 JWT secret**~~ **完成于：2026-06-13 —— 项目内置 64 位 hex 默认值 `f3b8a17c…314c`（256-bit）；上线仍建议通过环境变量 `JWT_SECRET` 覆盖。**

- [x] ~~**T05 — schedule 库的隔离策略决策**~~ **完成于：2026-06-13 —— 用户选择维持 public schema 共享，先清理冗余表：新增 `V3__drop_legacy_table.sql` 删除 `dwd_gl_ry_xffyxx`。**

- [x] ~~**T06 — Redis 是否必须**~~ **完成于：2026-06-13 —— 用户提供 `81.70.235.39:6380`，启用 Redis（JWT 登出黑名单 / AI 撤销快照 / WX access_token 缓存均生效）。**

---

## 🟡 代码内 TODO（demo → 真实实现）

> 依赖 T01-T04 凭证就绪。

- [x] ~~**T07 — `AuthServiceImpl.login` 接入微信 jscode2session**~~ **完成于：2026-06-13 —— 新增 `WxApiClient.jscode2session`（含 errcode 校验、网络错误映射 BizException），替换 demo 计算的 openid。**

- [x] ~~**T08 — `AuthServiceImpl.login` 新用户昵称/头像回填**~~ **完成于：2026-06-13 —— `LoginRequest` 扩展 `nickname` / `avatarUrl` 可选字段；新用户首次落库时使用，老用户忽略；老用户 unionid 缺失时回填。**

- [x] ~~**T09 — `AiServiceImpl.parse` 接入 DeepSeek**~~ **完成于：2026-06-13 —— 新增 `DeepSeekApiClient`（chat completions + JSON 模式 + 重试/超时），prompt 注入当前日期与用户已有 campus/klass 列表，输出按 EXISTING/NEW 状态映射。**

- [x] ~~**T10 — `NotifyServiceImpl.scanAndSend` 实现订阅消息发送**~~ **完成于：2026-06-13 —— 新增 `NotifySubscriptionMapper.selectRemindersFor`（DISTINCT ON 每用户次日首课），cron 改为 `0 0 20 * * *`（每日 20:00），成功 quota-1，43101/40037/41030 直接清零。**

---

## 🟢 基础设施 / 优化

> 不依赖凭证，决策后即可执行。

- [x] ~~**T12 — 评估是否移除 `spring-boot-starter-data-redis`**~~ **完成于：2026-06-13 —— T06 选 ①（接入真实 Redis），保留该依赖；access_token / blacklist / snapshot 均依赖 Redis 缓存。**

- [x] ~~**T13 — 种子用户的 demo 登录旁路（仅 dev）**~~ **完成于：2026-06-13 —— 选 ①。新增 `AuthDevController` 暴露 `POST /api/auth/demo-login?userId=...`，由 `@ConditionalOnProperty(auth.demo-login.enabled=true)` 控制生效；`WebMvcConfig` 放行该路径；`AuthService.demoLogin(userId)` 直接颁发 JWT。新增 `AuthProperties` 让 IDE 识别配置项。生产环境保持 `auth.demo-login.enabled=false`。**

- [x] ~~**T15 — 全项目注释覆盖**~~ **完成于：2026-06-13 —— 所有 entity/mapper/dto/vo/service/controller/config/common 文件加 Javadoc + 字段/方法注释；application.yml、pom.xml 按段加详细说明；新增 `V4__schema_comments.sql` 在 DB 中给 5 张业务表与全部字段加 PG `COMMENT ON`。78 源文件 mvn clean compile 通过。**

---

## ✅ 已完成

> 完成后从上面剪切到这里，按时间倒序排列。

- [x] ~~**T14 — `AuthInterceptor` Boolean 拆箱回滚**~~ **完成于：2026-06-12 —— 把 `if (redis.hasKey(...))` 改回 `if (Boolean.TRUE.equals(redis.hasKey(...)))` 并加注释说明（pipeline / transaction 模式 null 风险）。编译通过。**

- [x] ~~**T11 — Hikari 公网保活配置**~~ **完成于：2026-06-12 —— `application.yml` 的 `spring.datasource.hikari` 下加了 `keepalive-time: 30000` / `max-lifetime: 1740000` / `connection-test-query: SELECT 1`；重新打包启动 4.5s 完成，DB 写路径 `/api/auth/login` 验证通过。**
