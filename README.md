# 健康管家 · Vitalis

> 一款面向慢性病患者(默认场景:乙型肝炎)的健康管理 Web 应用。
> 后端 Spring Boot 3.5 + 前端 Vue 3.5,本地优先 / 可单机可服务端。

[![Java](https://img.shields.io/badge/Java-17-orange)](https://openjdk.org/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.5-brightgreen)](https://spring.io/)
[![Vue](https://img.shields.io/badge/Vue-3.5-42b883)](https://vuejs.org/)
[![TypeScript](https://img.shields.io/badge/TypeScript-strict-blue)](https://www.typescriptlang.org/)
[![License](https://img.shields.io/badge/license-MIT-blue)](LICENSE)

## ✨ 核心能力

- **以病种为核心组织数据**:一个病种 → 多个药物 / 多个检测指标 / 多次复诊
- **每日用药打卡**:勾选即记录,自动联动库存扣减;连续打卡 / 当月依从率自动统计
- **检测指标趋势**:折线图 + 正常范围参考
- **复诊日程管理**:即将复诊高亮提醒,可标记完成
- **库存预警**:低于阈值时首页与用药页同时提示
- **用药提醒**:Web Notification,自动按 `reminderTime` 触发
- **数据导入 / 导出**:JSON 备份 + 一键恢复
- **JWT 多端点鉴权 + 头像上传**:走 HTTP 后端时启用

## 🏗️ 技术栈

| 层 | 技术 |
|---|---|
| **后端** | Spring Boot 3.5 · MyBatis · MySQL 8.0 · JJWT 0.12 · Lombok · JSR-310 · Logback |
| **前端** | Vue 3.5 · TypeScript · Vite 6 · Pinia · Vue Router 4 · Tailwind v4 · shadcn-vue |
| **前端库** | axios · @unovis/vue · vue-sonner · date-fns · lucide-vue-next · @vueuse/core |

## 📁 项目结构

```
vitalis/
├── pom.xml                  ← 后端 Maven 配置
├── mvnw / mvnw.cmd          ← Maven Wrapper(跨平台)
├── .mvn/                    ← Wrapper 配置
├── src/main/java/com/levionyx/vitalis/
│   ├── VitalisApplication.java
│   ├── common/              ← ApiResult / BizException / ErrorCode / GlobalExceptionHandler
│   ├── config/              ← Cors / Jackson / Jwt / WebMvc 配置
│   ├── controller/          ← 9 个 Controller,共 36 个 REST 端点
│   ├── dto/                 ← 请求/响应 DTO
│   ├── entity/              ← MyBatis 实体
│   ├── mapper/              ← MyBatis 接口 + XML
│   ├── security/            ← AuthInterceptor / JwtUtil / PasswordUtil
│   └── service/             ← 业务逻辑
├── src/main/resources/
│   ├── application.yaml     ← 主配置(profile-aware)
│   ├── application-dev.yaml ← dev:localhost MySQL
│   ├── application-prod.yaml← prod:全部从环境变量
│   ├── logback-spring.xml   ← 日志(控制台 + 文件 + 按日切割)
│   ├── ddl.sql              ← users 表 DDL
│   └── mapper/              ← MyBatis XML
│
├── vitalis-ui/              ← 前端项目
│   ├── package.json
│   ├── .env.development     ← dev:localhost 后端
│   ├── .env.example         ← 模板
│   ├── docs/
│   │   ├── STRUCTURE.md     ← 前端目录规范
│   │   └── API.md / SQL.md  ← 旧文档(已合并到根)
│   ├── public/
│   └── src/
│       ├── App.vue
│       ├── layouts/AppLayout.vue
│       ├── views/           ← 9 个页面级组件(HomeView / MedicationView / ...)
│       ├── components/      ← 可复用 UI(AddAppointmentDialog / IndicatorChart)
│       ├── composables/     ← 业务逻辑(9 个 useXxxCrud)
│       ├── services/       ← 数据访问(local / http 两种实现)
│       ├── stores/          ← Pinia 状态
│       ├── api/             ← axios 客户端
│       ├── lib/             ← 工具函数(纯)
│       └── router/          ← 路由表
│
├── docs/
│   ├── STRUCTURE.md         ← 旧结构文档(已并入根 README,保留作历史)
│   └── (其他文档)
│
└── README.md                ← 你在这里
```

## 🚀 快速开始

### 前置要求

| 工具 | 版本 | 用途 |
|---|---|---|
| JDK | 17+ | 跑后端 |
| Maven | 3.9+(或用 mvnw) | 构建后端 |
| MySQL | 8.0+ | 数据库 |
| Node.js | 20.19+ 或 22.12+ | 跑前端 |
| pnpm 或 npm | - | 装前端依赖 |

### 1. 初始化数据库

```bash
mysql -uroot -p -e "CREATE DATABASE IF NOT EXISTS vitalis DEFAULT CHARSET utf8mb4;"
mysql -uroot -p vitalis < src/main/resources/ddl.sql
```

### 2. 启动后端

```bash
# 在项目根目录
./mvnw spring-boot:run
# Windows: mvnw.cmd spring-boot:run

# 或用系统 mvn
mvn spring-boot:run
```

默认 dev profile 跑在 `http://localhost:8080`,会连 `localhost:3306` 的 MySQL。
后端启动日志里看到 `Started VitalisApplication` 即成功。

### 3. 启动前端

```bash
cd vitalis-ui
npm install
npm run dev
```

前端默认跑在 `http://localhost:5173`,通过 `VITE_API_BASE_URL=http://localhost:8080/api` 连后端。

### 4. 完整链路

```
浏览器 → http://localhost:5173
    ↓
vite dev server (代理 /api 路径)
    ↓
http://localhost:8080  (Spring Boot)
    ↓
localhost:3306  (MySQL)
```

## 📚 文档

| 文档 | 内容 |
|---|---|
| [docs/API.md](vitalis-ui/docs/API.md) | 36 个 REST 端点契约 |
| [docs/SQL.md](vitalis-ui/docs/SQL.md) | 数据库表结构 + 索引 + 级联策略 |
| [docs/STRUCTURE.md](vitalis-ui/docs/STRUCTURE.md) | 前端目录结构 + 命名规范 + 依赖方向 |
| [vitalis-ui/STRUCTURE.md](vitalis-ui/docs/STRUCTURE.md) | 同上(本项目保留) |

## 🔌 配置

### 后端配置

`src/main/resources/application.yaml` 主配置 + profile 覆盖:

| Profile | 文件 | 用途 |
|---|---|---|
| 默认 / dev | `application-dev.yaml` | 本地开发,密码是 `355974` |
| prod | `application-prod.yaml` | 生产,**全部从环境变量读** |

**关键环境变量**(生产必填):

```bash
export DB_URL=jdbc:mysql://your-mysql:3306/vitalis
export DB_USERNAME=your_user
export DB_PASSWORD=your_secure_pwd
export JWT_SECRET=$(openssl rand -base64 64)  # 至少 256 位
export UPLOAD_DIR=/var/lib/vitalis/uploads
```

### 前端配置

`vitalis-ui/.env.development`(已提交):

```env
VITE_DRIVER=http                          # local / http 切换
VITE_API_BASE_URL=http://localhost:8080/api
```

部署到生产时,创建 `vitalis-ui/.env.production`:

```env
VITE_DRIVER=http
VITE_API_BASE_URL=https://api.your-domain.com/api
```

**不要把 `.env.production` 提交到 git**(虽然当前没在 .gitignore,但生产密钥应该用 CI/CD 注入)。

## 🏗️ 架构

### 后端模块

| 模块 | 职责 |
|---|---|
| `common/` | 全局响应包装 / 异常 / 错误码 |
| `config/` | CORS / Jackson / JWT / 拦截器注册 |
| `security/` | JWT 工具 / 鉴权拦截器 / 当前用户解析 |
| `controller/` | 9 个 REST 控制器,共 36 个端点 |
| `service/` | 业务逻辑,事务管理(MedicationLogService 用 `@Transactional`) |
| `mapper/` + XML | MyBatis 数据访问层 |
| `dto/` | 请求体 / 响应体,字段名映射(eg. `apptDate` → `date`) |
| `entity/` | 7 张表的实体类 |

### 前端模块

| 模块 | 职责 |
|---|---|
| `views/` | 路由对应的页面级组件 |
| `layouts/` | 全局布局(AppLayout) |
| `components/` | 可复用 UI 组件 |
| `composables/` | 业务逻辑(useDiseaseCrud / useMedicationLogCrud) |
| `services/` | 数据访问抽象(localStorage / http 两种实现可切换) |
| `api/` | axios 客户端封装 |
| `stores/` | Pinia 全局状态 |
| `lib/` | 纯工具函数 |

## 🛣️ API 概览

完整的 36 个端点见 [vitalis-ui/docs/API.md](vitalis-ui/docs/API.md),摘要:

| 章节 | 端点数 | 关键能力 |
|---|---|---|
| 1 鉴权 | 4 | 注册 / 登录 / 登出 / refresh |
| 2 我的 | 3 | 获取 / 修改资料 / 校验密码 |
| 3 病种 | 5 | CRUD |
| 4 药物 | 5 | CRUD,级联用药日志 |
| 5 用药打卡 | 3 | 列表 / toggle(事务联动库存) / 删除 |
| 6 检测指标 | 5 | CRUD,级联检测记录 |
| 7 检测记录 | 3 | 列表 / 创建 / 删除 |
| 8 复诊日程 | 5 | CRUD,带日期过滤 |
| 9 备份 | 3 | 导出 / 导入 / 重置 |

## 🚢 部署

### 后端打包

```bash
./mvnw clean package -DskipTests
# 产物:target/vitalis-0.0.1-SNAPSHOT.jar
```

### 前端打包

```bash
cd vitalis-ui
npm run build
# 产物:vitalis-ui/dist/
```

### 反向代理(Nginx 示例)

```nginx
server {
    listen 80;
    server_name your-domain.com;
    root /var/www/vitalis-ui/dist;

    # 前端静态资源 + SPA fallback
    location / {
        try_files $uri $uri/ /index.html;
    }

    # 后端 API 反代
    location /api/ {
        proxy_pass http://127.0.0.1:8080/api/;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        client_max_body_size 5M;  # 头像上传需要
    }
}
```

## 🧪 测试

后端:

```bash
./mvnw test
```

前端:

```bash
cd vitalis-ui
npm run type-check   # 类型检查
```

## 🔒 安全

- 密码 SHA-256(开发);**生产建议换 bcrypt + 唯一盐**
- JWT 有效期 30 分钟 / refreshToken 30 天
- 头像 multipart 上传 2MB 限制
- API 通过 `AuthInterceptor` 强制鉴权
- CORS 白名单(开发:localhost:5173 / 4173)

**生产前必做**:
- [ ] 改 `application-prod.yaml`,所有敏感字段从环境变量读
- [ ] JWT secret 至少 256 位,base64 编码
- [ ] 数据库密码使用强密码
- [ ] 启用 HTTPS(Let`s Encrypt)
- [ ] 头像存储换 OSS / S3(本地存储不跨主机)
- [ ] 添加 API 限流(基于 Redis)

## 📝 技术决策

### 后端

- **MyBatis 而非 JPA**:SQL 可控,联表 / 级联 / 动态 SQL 写起来更顺
- **JJWT 0.12**:HS256 签名 + claims 存 userId,无状态鉴权
- **Logback + Profile**:dev 控制台 + 文件,prod 只写文件
- **MySQL `caching_sha2_password`**:URL 加 `allowPublicKeyRetrieval=true`

### 前端

- **Vue 3.5 + `<script setup>` + Composition API**:全量使用
- **Pinia + useStorage**:响应式 + localStorage 自动同步
- **axios 而非 fetch**:拦截器统一处理 token / ApiResult,10s 超时
- **@unovis/vue 替代 recharts**:更轻,API 接近 d3
- **vue-sonner**:顶部居中 toast
- **hash 模式路由**:无后端部署最稳,刷新不掉链

## 📜 脚本

后端:

| 命令 | 说明 |
|---|---|
| `./mvnw spring-boot:run` | 启动后端 |
| `./mvnw test` | 跑单元测试 |
| `./mvnw clean package` | 打 JAR |

前端:

| 命令 | 说明 |
|---|---|
| `npm run dev` | 启动 dev server |
| `npm run build` | 类型检查 + 生产构建 |
| `npm run preview` | 预览构建产物 |
| `npm run type-check` | 仅类型检查 |

## 🤝 贡献

提交前:
1. 后端跑通 `./mvnw test`
2. 前端跑 `npm run type-check` 和 `npm run build`
3. 关键功能(打卡、级联删除)手动跑一遍

## 📄 License

[MIT](LICENSE)
