# 前端项目结构

> 目录与文件命名规范,新人上手必读。

## 目录布局

```
src/
├── main.ts                      ← 应用入口
├── App.vue                      ← 根组件(只挂载 <AppLayout> + <RouterView>)
├── api/
│   ├── httpClient.ts            ← fetch/axios 封装(token 注入 / 错误统一处理)
│   ├── auth.ts                  ← token 读写(sessionStorage)
│   ├── upload.ts                ← multipart 文件上传
│   └── index.ts                 ← 导出
├── lib/                         ← 工具函数(**纯函数 / 不依赖运行时**)
│   ├── format.ts                ← 日期格式化
│   ├── hash.ts                  ← SHA-256(本地场景)
│   ├── image.ts                 ← canvas 图片压缩
│   ├── presets.ts               ← 默认数据预设
│   ├── types.ts                 ← 领域模型类型
│   └── utils.ts
├── services/                    ← 数据访问层(可切换 local / http)
│   ├── types.ts                 ← HealthService 接口契约
│   ├── localHealthService.ts    ← 默认:localStorage
│   ├── httpHealthService.ts     ← HTTP 模式:VITE_DRIVER=http
│   └── index.ts                 ← 工厂 + useHealthService()
├── stores/
│   └── appData.ts               ← Pinia 全局状态(用 useStorage 持久化)
├── composables/                 ← 业务逻辑(可复用,返回 store)
│   ├── useAppData.ts
│   ├── useDiseaseCrud.ts
│   ├── useMedicationCrud.ts
│   ├── useMedicationLogCrud.ts
│   ├── useIndicatorCrud.ts
│   ├── useAppointmentCrud.ts
│   ├── useRecordCrud.ts
│   ├── useUserProfileCrud.ts
│   ├── useReminders.ts          ← 浏览器通知
│   └── useStreak.ts
├── components/                  ← **可复用** UI 组件(无业务逻辑)
│   ├── ui/                      ← shadcn-vue 原子组件
│   ├── IndicatorChart.vue       ← @unovis/vue 图表封装
│   ├── AddAppointmentDialog.vue
│   └── AddRecordDialog.vue
├── layouts/                     ← 布局 / 框架
│   └── AppLayout.vue            ← 顶栏 + 底栏 + RouterView 容器
├── views/                       ← **页面级**组件(每个对应一个路由)
│   ├── HomeView.vue             ← /home          首页
│   ├── MedicationView.vue       ← /medication    用药打卡
│   ├── IndicatorView.vue        ← /indicators     指标记录
│   ├── AppointmentView.vue     ← /appointments   复诊日程
│   ├── ProfileView.vue          ← /profile        我的
│   ├── SettingsView.vue         ← /settings       设置
│   ├── AuthView.vue             ← 未登录时的登录/注册页
│   ├── BackupView.vue           ← 备份 / 恢复
│   └── DiseaseDetailView.vue    ← 病种详情(被 SettingsView 调用)
└── router/
    └── index.ts                 ← 路由表
```

## 命名规范

| 类型 | 后缀 | 例子 |
|---|---|---|
| **页面级**(路由对应) | `XxxView.vue` | `HomeView.vue`, `ProfileView.vue` |
| **可复用组件** | 功能名 / 名词 | `IndicatorChart.vue`, `AddAppointmentDialog.vue` |
| **布局** | `XxxLayout.vue` | `AppLayout.vue` |
| **对话框** | `XxxDialog.vue` | `AddAppointmentDialog.vue` |
| **composable** | `useXxx.ts` | `useDiseaseCrud.ts` |
| **Pinia store** | `xxxStore.ts` 或 `xxx.ts` | `appData.ts` |

## 目录职责

| 目录 | 放什么 | 不放什么 |
|---|---|---|
| `views/` | 路由对应的页面 | 通用业务组件 |
| `components/` | 通用业务 / UI 组件 | 页面级组件 |
| `layouts/` | 全局框架(AppLayout) | 业务页面 |
| `composables/` | 业务逻辑封装 | 视图模板 |
| `lib/` | 纯函数工具(无副作用、不依赖运行时) | 任何 Vue / 状态 / HTTP 相关 |
| `api/` | HTTP 客户端、token、文件上传 | UI 渲染、纯业务逻辑 |
| `services/` | 数据访问(API / 本地) | UI 渲染 |
| `stores/` | Pinia 全局状态 | 业务逻辑 |

## 路由 → 视图 对照

| 路径 | 视图文件 | tab 名 |
|---|---|---|
| `/` | (重定向到 `/home`) | — |
| `/home` | `views/HomeView.vue` | 首页 |
| `/medication` | `views/MedicationView.vue` | 用药 |
| `/indicators` | `views/IndicatorView.vue` | 指标 |
| `/appointments` | `views/AppointmentView.vue` | 复诊 |
| `/profile` | `views/ProfileView.vue` | 我的 |
| `/settings` | `views/SettingsView.vue` | (从我的页进入) |

## 依赖方向

```
views/  →  composables/  →  services/  →  api/
   ↑           ↑                ↑            ↑
 layouts/   stores/         stores/      lib/
   ↑
components/  ←  通用 UI 任意处可用
```

**规则**:
- `views/` 可以依赖任何下层
- `composables/` 不依赖 `views/`(避免循环)
- `services/` 不依赖 `composables/`(纯数据层)
- `lib/` 不依赖任何上层(纯函数)
- `components/` 不依赖 `views/`(只做展示)
