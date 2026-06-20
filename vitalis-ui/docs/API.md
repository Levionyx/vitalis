# 健康管家 — 后端 API 契约

> 本文档给出「健康管家」前后端对接所需的全部 REST 端点，供后端工程师实现并与前端联调使用。
> 前端通过 [src/services/httpHealthService.ts](../src/services/httpHealthService.ts) 调用本套接口；
> 默认驱动为 localStorage（[src/services/localHealthService.ts](../src/services/localHealthService.ts)），
> 通过 `VITE_DRIVER=http` 与 `VITE_API_BASE_URL=https://your.api/api` 切换为 HTTP 实现。

---

## 0. 通用约定

### 基础信息

| 项        | 值                                                                    |
|----------|----------------------------------------------------------------------|
| 协议       | HTTPS                                                                |
| 字符集      | UTF-8                                                                |
| 数据格式     | JSON                                                                 |
| Base URL | 由环境变量 `VITE_API_BASE_URL` 注入；本文档所有路径均以 `/api` 为前缀示例                  |
| 鉴权       | 登录后下发 `accessToken`，后续请求需在 Header 携带 `Authorization: Bearer <token>` |
| 时区       | 服务端统一使用 UTC 存储，Date/Time 字段以 ISO-8601 字符串返回                          |

### 通用响应结构

所有接口返回统一的 `ApiResult` 包装：

```jsonc
{
  "code": 0,        // 业务状态码；0 表示成功
  "data": <T>,      // 业务数据；类型见各接口
  "message": "ok"   // 人类可读消息；失败时为错误描述
}
```

### 业务错误码

| code  | 含义             |
|-------|----------------|
| 0     | 成功             |
| 40001 | 参数校验失败         |
| 40100 | 未登录 / token 失效 |
| 40300 | 无权操作           |
| 40400 | 资源不存在          |
| 40900 | 资源冲突（如名称重复）    |
| 50000 | 服务器内部错误        |

### HTTP 状态码

- `200` 业务成功
- `400` 参数错误
- `401` 未登录
- `403` 无权
- `404` 资源不存在
- `500` 服务器错误

### 时间字段格式

- `createdAt`：ISO-8601 字符串（`2026-06-07T08:00:00.000Z`）
- `date`：业务日期 `YYYY-MM-DD`
- `time`：业务时间 `HH:mm`（24h 制）
- `takenAt`：业务时间 `HH:mm`

### 分页

本系统全部列表数据规模较小（单用户维度），默认不分页。如未来需要可在 Query 里加 `?page=&pageSize=`，响应外加
`pagination: { total, page, pageSize }`。

---

## 1. 认证 Auth

### 1.1 注册 `POST /api/auth/register`

> 创建用户档案并自动登录，返回 accessToken。

请求体：

```jsonc
{
  "nickname": "张三",          // string, 必填, 长度 1-20
  "password": "123456",        // string, 必填, 长度 ≥ 4
  "avatar": "data:image/png;base64,..." // string, 可选
}
```

成功响应 `data`：

```jsonc
{
  "user": {
    "id": "user_001",
    "nickname": "张三",
    "avatar": "data:image/png;base64,...",
    "createdAt": "2026-06-07T08:00:00.000Z"
  },
  "accessToken": "eyJhbGciOi...",
  "refreshToken": "rt_xxx"
}
```

> 注意：`UserProfile.password`（SHA-256 hex）由后端保管，前端只接收 `id/nickname/avatar/createdAt`，
> 不返回 `password` 字段。

### 1.2 登录 `POST /api/auth/login`

请求体：

```jsonc
{ "nickname": "张三", "password": "123456" }
```

成功响应：同 1.1 `data`。

### 1.3 登出 `POST /api/auth/logout`

> 将当前 token 标记失效（黑名单 / 清理 refresh）。
> 请求需鉴权。响应 `data: null`。

### 1.4 刷新 token `POST /api/auth/refresh`

请求体：`{ "refreshToken": "rt_xxx" }`  
成功响应：同 1.1 `data`（含新 accessToken）。

---

## 2. 我的 Me

### 2.1 获取当前用户 `GET /api/me`

> 拉取当前登录用户的完整档案。

成功响应 `data`：

```jsonc
{
  "id": "user_001",
  "nickname": "张三",
  "avatar": "data:image/png;base64,...",
  "createdAt": "2026-06-07T08:00:00.000Z"
}
```

### 2.2 修改资料 `PUT /api/me`

请求体（至少传一个字段）：

```jsonc
{
  "nickname": "李四",                 // string, 可选
  "password": "new-password",         // string, 可选, ≥4 位
  "avatar": "data:image/png;base64,.."// string, 可选
}
```

成功响应 `data`：同 2.1。

### 2.3 校验密码 `POST /api/me/verify-password`

请求体：`{ "password": "123456" }`  
成功响应 `data`：`{ "ok": true }` / `{ "ok": false }`。

---

## 3. 病种 Disease

### 3.1 列表 `GET /api/diseases`

成功响应 `data`：`Disease[]`

```jsonc
[{
  "id": "disease_001",
  "name": "乙型肝炎",
  "description": "慢性乙型病毒性肝炎",
  "createdAt": "2026-06-07T08:00:00.000Z"
}]
```

### 3.2 详情 `GET /api/diseases/:id`

成功响应 `data`：`Disease`

### 3.3 创建 `POST /api/diseases`

请求体：

```jsonc
{ "name": "高血压", "description": "原发性高血压" }
```

成功响应 `data`：新创建的 `Disease`（含 `id`、`createdAt`）。

### 3.4 更新 `PUT /api/diseases/:id`

请求体（任选字段）：`{ "name"?: string, "description"?: string }`

### 3.5 删除 `DELETE /api/diseases/:id`

> **级联删除**：同病种下所有 medications、healthIndicators、appointments，
> 以及这些 medications 的 medicationLogs、这些 indicators 的 healthRecords 一并删除。
> 响应 `data: null`，HTTP 204 或 200。

---

## 4. 药物 Medication

### 4.1 列表 `GET /api/medications`

支持 Query：`?diseaseId=` 限定某病种。

### 4.2 详情 `GET /api/medications/:id`

### 4.3 创建 `POST /api/medications`

请求体：

```jsonc
{
  "diseaseId": "disease_001",     // 必填
  "name": "恩替卡韦",              // 必填
  "dosage": "0.5mg",
  "frequency": "每日一次",
  "reminderTime": "08:00",        // HH:mm, 可选
  "stock": 30,                    // 整数 ≥ 0
  "stockWarningLevel": 7,         // 整数 ≥ 0
  "isActive": true
}
```

### 4.4 更新 `PUT /api/medications/:id`

请求体：任选字段同 4.3。

### 4.5 删除 `DELETE /api/medications/:id`

> 级联删除该药物的 medicationLogs。

---

## 5. 用药打卡 MedicationLog

### 5.1 列表 `GET /api/medication-logs`

支持 Query：

- `?from=YYYY-MM-DD&to=YYYY-MM-DD` 限定区间
- `?medicationId=` 限定药物

### 5.2 切换打卡 `POST /api/medications/:id/logs/toggle`

> 「toggle」语义：
> - 若当日无记录 → 新建 taken=true，stock-1
> - 若存在 taken=true → 删除记录，stock+1
> - 若存在 taken=false（占位）→ 改为 taken=true，stock-1
>
> 服务端需在事务中处理库存调整与日志生成。

请求体：`{ "date": "YYYY-MM-DD" }`

成功响应 `data`：

- 取已服后状态：`MedicationLog`（taken=true）或 `null`（取消）

### 5.3 删除 `DELETE /api/medication-logs/:id`

---

## 6. 检测指标 HealthIndicator

### 6.1 列表 `GET /api/indicators`

支持 Query：`?diseaseId=`

### 6.2 详情 `GET /api/indicators/:id`

### 6.3 创建 `POST /api/indicators`

请求体：

```jsonc
{
  "diseaseId": "disease_001",
  "name": "ALT",
  "unit": "U/L",
  "normalMin": 0,          // 数字, 可选
  "normalMax": 40,         // 数字, 可选
  "description": "谷丙转氨酶"
}
```

### 6.4 更新 `PUT /api/indicators/:id`

### 6.5 删除 `DELETE /api/indicators/:id`

> 级联删除该指标的 healthRecords。

---

## 7. 检测数值记录 HealthRecord

### 7.1 列表 `GET /api/records`

支持 Query：`?indicatorId=`、`?from=YYYY-MM-DD&to=YYYY-MM-DD`

### 7.2 创建 `POST /api/records`

请求体：

```jsonc
{
  "indicatorId": "ind_001",
  "date": "2026-06-07",
  "value": 35.5,
  "note": "复查结果"
}
```

### 7.3 删除 `DELETE /api/records/:id`

---

## 8. 复诊日程 Appointment

### 8.1 列表 `GET /api/appointments`

支持 Query：`?diseaseId=`、`?from=YYYY-MM-DD&to=YYYY-MM-DD`、`?completed=true|false`

### 8.2 详情 `GET /api/appointments/:id`

### 8.3 创建 `POST /api/appointments`

请求体：

```jsonc
{
  "diseaseId": "disease_001",
  "date": "2026-07-01",
  "time": "09:30",          // 可选
  "hospital": "协和医院",     // 可选
  "doctor": "张医生",         // 可选
  "purpose": "肝功能复查",
  "completed": false,
  "note": "空腹"
}
```

### 8.4 更新 `PUT /api/appointments/:id`

### 8.5 删除 `DELETE /api/appointments/:id`

---

## 9. 备份与恢复 Backup

### 9.1 导出 `GET /api/backup`

> 返回当前用户的完整应用数据快照，对应前端 `AppData` 结构。

成功响应 `data`：

```jsonc
{
  "userProfile": { "nickname": "张三", "createdAt": "..." },
  "diseases": [...],
  "medications": [...],
  "medicationLogs": [...],
  "healthIndicators": [...],
  "healthRecords": [...],
  "appointments": [...],
  "initialized": true
}
```

### 9.2 导入 `POST /api/backup/import`

> 用上传的快照覆盖当前用户的所有业务数据。事务内执行。

请求体：同 9.1 `data` 结构。  
成功响应 `data: null`。

### 9.3 重置 `POST /api/backup/reset`

> 清空当前用户的所有业务数据（不删除账户本身）。  
> 成功响应 `data: null`。

---

## 10. 用药提醒 Medication Reminder（可选）

> 前端目前基于浏览器 Web Notification + setInterval 自检；
> 若希望改为服务端推送，可补充以下端点（需要长连接或第三方推送）：

- `GET  /api/reminders/next?hours=24` — 获取接下来 N 小时内需要服药的清单
- `POST /api/devices/register`         — 注册浏览器 PushSubscription
- `POST /api/devices/unregister`       — 注销浏览器 PushSubscription

此章节为可选扩展，不影响核心功能。

---

## 11. 鉴权 & 跨域建议

1. **CORS**：后端需放开 `Access-Control-Allow-Origin` 至少为前端部署域名；credentials 模式下同时放开 `Allow-Credentials`。
2. **Cookie / Token**：建议使用 `Authorization: Bearer` 而非 Cookie，避免移动端 PWA 场景的跨域限制。
3. **Token 刷新**：accessToken 建议 TTL 30 分钟，refreshToken 30 天；前端在 401 时自动调用 `/auth/refresh`。
4. **限流**：登录/注册端点应做 IP 限流（5 次/分钟），其余按用户限流（60 次/分钟）。
5. **HTTPS**：生产环境必须 HTTPS，否则 Web Notification 注册会失败。

---

## 12. 对接步骤

1. 后端按本文档实现全部端点；先用 Postman / Apifox 验证基本 CRUD。
2. 前端在 `.env.production` 中设置：
   ```bash
   VITE_DRIVER=http
   VITE_API_BASE_URL=https://api.your-domain.com/api
   ```
3. `pnpm build` 后部署到静态服务器（Nginx / Vercel / 静态 OSS + CDN）。
4. 联调时重点验证：
    - 注册后立即能拉取到 `/me`
    - 打卡时库存与日志同步
    - 删除病种是否级联清理
    - 数据导入/导出格式一致

> 详细表结构见 [SQL.md](./SQL.md)。
