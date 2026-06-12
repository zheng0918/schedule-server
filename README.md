# schedule-server

Spring Boot 后端服务，支撑课表小程序 v3 UI：微信登录、校区/班级/课表 CRUD、AI 解析与应用、撤销、课时统计、课时费明细、历史课表和订阅提醒。

## 启动

1. `docker compose up -d`
2. 配置环境变量（可参考 `.env.example`）
3. `mvn spring-boot:run`

开发环境下 `WX_APPID/WX_SECRET/DEEPSEEK_API_KEY` 可保持 placeholder，登录和 AI 解析会走本地可演示逻辑。

## 主要接口

- `POST /api/auth/login`
- `POST /api/auth/logout`
- `GET /api/user/me`
- `PUT /api/user/me`
- `GET/POST/PUT/DELETE /api/campus`
- `GET/POST/PUT/DELETE /api/klass`
- `GET/POST/PUT/DELETE /api/schedule`
- `POST /api/ai/parse`
- `POST /api/ai/apply`
- `POST /api/ai/undo`
- `GET /api/stats/summary`
- `GET /api/stats/detail`
- `GET /api/stats/fee-detail`
- `GET /api/stats/history`
- `POST /api/notify/subscribe`
