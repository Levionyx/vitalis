# 健康管家 · Vitalis

> 一款面向慢性病患者（默认场景：乙型肝炎）的本地优先（local-first）健康管理 Web 应用。
> Vue 3.5 + TypeScript + Vite 6 + Tailwind v4 + Pinia + @unovis/vue。

## ✨ 核心能力

- **以病种为核心组织数据**：一个病种关联多个药物、多个检测指标、多次复诊。
- **每日用药打卡**：勾选即记录，自动联动库存扣减；连续打卡 / 当月依从率自动计算。
- **检测指标趋势**：折线图 + 正常范围参考，@unovis/vue 渲染。
- **复诊日程管理**：即将复诊高亮提醒，可标记完成。
- **库存预警**：低于阈值时首页与用药页同时提示。
- **用药提醒**：基于 Web Notification，开关可切；自动按 `reminderTime` 触发。
- **数据导入 / 导出**：JSON 备份 + 一键恢复。
- **本地账户**：首次注册后下次进入要求密码解锁；密码用 SHA-256 哈希存储。

## 🚀 启动

```bash
npm install
npm run dev        # http://localhost:5173/
npm run build      # 类型检查 + 生产构建
npm run preview    # 预览构建产物
```

## 📁 目录结构

```
src/
├── api/           # axios 封装
├── lib/           # 工具函数(纯)
├── services/      # 数据访问(localStorage / http 两种实现)
├── stores/        # Pinia 全局状态
├── composables/   # 业务逻辑(useDiseaseCrud / useMedicationLogCrud 等)
├── components/    # 可复用 UI(对话框、图表、shadcn)
├── layouts/       # 布局(AppLayout)
└── views/         # 路由对应页面(HomeView / MedicationView / ...)
```

完整规范见 [docs/STRUCTURE.md](docs/STRUCTURE.md)。

## 📁 目录结构

```
src/
├── App.vue                 # 根组件
├── main.ts                 # 入口
├── assets/main.css         # Tailwind v4 入口 + 设计 token
├── router/index.ts         # hash 模式路由表
├── lib/                    # 纯工具与领域类型
│   ├── types.ts            # 全局领域模型 + zod schema
│   ├── presets.ts          # 首次启动的"乙肝"模板
│   ├── utils.ts            # cn() 等
│   ├── hash.ts             # SubtleCrypto SHA-256
│   └── format.ts           # 日期/时间格式化
├── stores/appData.ts       # Pinia store (useStorage 同步 localStorage)
├── composables/            # 业务 composables
│   ├── useAppData.ts
│   ├── useDiseaseCrud.ts          # 级联删除
│   ├── useMedicationCrud.ts       # 级联删除 logs
│   ├── useMedicationLogCrud.ts    # toggle 联动库存
│   ├── useIndicatorCrud.ts        # 级联删除 records
│   ├── useRecordCrud.ts
│   ├── useAppointmentCrud.ts
│   ├── useUserProfileCrud.ts      # 哈希密码
│   ├── useStreak.ts               # 连续打卡 / 依从率
│   └── useReminders.ts            # Web Notification 定时
├── components/
│   ├── AppShell.vue        # 登录守卫 + 底部 Tab 导航
│   ├── AuthScreen.vue      # 介绍 / 注册 / 登录三视图
│   ├── DiseaseDetail.vue   # 病种详情：药物 + 指标
│   ├── IndicatorChart.vue  # @unovis/vue 折线图
│   ├── AddRecordDialog.vue
│   ├── AddAppointmentDialog.vue
│   ├── DataExport.vue
│   ├── tabs/               # 6 个 Tab 页面
│   │   ├── TabHome.vue
│   │   ├── TabMedication.vue
│   │   ├── TabIndicators.vue
│   │   ├── TabAppointments.vue
│   │   ├── TabProfile.vue
│   │   └── TabSettings.vue
│   └── ui/                 # 通用 UI 原子（自建 shadcn-vue 风格）
├── services/               # 数据访问抽象（前后端切换点）
│   ├── types.ts            # HealthService 接口
│   ├── localHealthService.ts   # 默认：localStorage 实现
│   ├── httpHealthService.ts    # 远端实现骨架
│   └── index.ts            # 工厂（按 VITE_DRIVER 切换）
└── api/                    # HTTP 客户端
    ├── httpClient.ts       # fetch 封装 + ApiResult 解析
    └── index.ts
docs/
├── API.md                  # 完整 REST 接口契约
└── SQL.md                  # MySQL DDL + 索引/级联说明
```

## 🔌 切换到后端 API

1. 后端按 [docs/API.md](./docs/API.md) 实现。
2. 在 `.env.production` 中设置：
   ```env
   VITE_DRIVER=http
   VITE_API_BASE_URL=https://api.your-domain.com/api
   ```
3. 构建后 `services/index.ts` 工厂会自动选择 `httpHealthService`，
   `composables/` 之后只需把内部 store 操作替换为对 `useHealthService()` 的调用即可。

> 当前 composables 仍然直接读写 Pinia store（`useStorage` 自动同步 localStorage），
> 这是为了保证离线可用；切换到 HTTP 后，建议改为「远端拉数据 → 写入 store → 渲染」的同步模式。

## 🎨 设计 Token

所有颜色/圆角/字体走设计 token，CSS 变量定义在 [src/assets/main.css](./src/assets/main.css)。

- 主色：薄荷绿（OKLCH hue 170）
- 状态色：success（绿）、warning（橙）、destructive（红），无紫色
- 圆角：基础 0.75rem，提供 sm / md / lg / xl

## 🧱 技术决策

- **Vue 3.5 + `<script setup>` + Composition API** 全量使用。
- **Pinia + `useStorage`** 让 ref 响应式自动同步到 localStorage；跨 Tab 通过浏览器 `storage` 事件。
- **vee-validate 4 + zod** 替代手写校验；表单失败时统一 toast 提示。
- **@unovis/vue** 替代 recharts：更轻、API 接近 d3；颜色变量直接走 CSS token。
- **lucide-vue-next** 全量图标；禁用 emoji 当 UI 图标。
- **vue-sonner** 顶部居中 toast，rich-colors 风格。

## 📜 脚本

| 命令                   | 说明              |
|----------------------|-----------------|
| `npm run dev`        | 启动开发服务器         |
| `npm run build`      | 类型检查 + 生产构建     |
| `npm run preview`    | 本地预览构建产物        |
| `npm run type-check` | 仅做 vue-tsc 类型检查 |
