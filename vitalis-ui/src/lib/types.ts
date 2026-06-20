/**
 * 全局领域模型类型定义。
 *
 * 所有数据在客户端通过 localStorage 持久化（useStorage）。
 * 后端接口（见 docs/API.md）使用与此处一致的结构，前端通过 services 抽象层调用。
 */

/** 用户档案（本地账户） */
export interface UserProfile {
    /** 用户唯一 ID（HTTP 模式由后端返回；本地模式由前端生成） */
    id: string
    /** 昵称 */
    nickname: string
    /** 本地密码（SHA-256 hex 形式，不存明文） */
    password: string
    /** 头像 base64 或 URL */
    avatar?: string
    /** 创建时间，ISO 字符串 */
    createdAt: string
}

/** 病种 */
export interface Disease {
    id: string
    name: string
    description?: string
    createdAt: string
}

/** 药物 */
export interface Medication {
    id: string
    diseaseId: string
    name: string
    /** 剂量描述，如 "0.5mg" */
    dosage: string
    /** 频次描述，如 "每日一次" */
    frequency: string
    /** 用药提醒时间，HH:mm */
    reminderTime?: string
    /** 当前库存 */
    stock: number
    /** 低库存预警阈值 */
    stockWarningLevel: number
    /** 是否正在服用 */
    isActive: boolean
    createdAt: string
}

/** 每日用药打卡记录 */
export interface MedicationLog {
    id: string
    medicationId: string
    /** 日期 YYYY-MM-DD */
    date: string
    taken: boolean
    /** 打卡时间 HH:mm */
    takenAt?: string
    note?: string
}

/** 检测指标定义 */
export interface HealthIndicator {
    id: string
    diseaseId: string
    name: string
    unit: string
    normalMin?: number
    normalMax?: number
    description?: string
}

/** 检测数值记录 */
export interface HealthRecord {
    id: string
    indicatorId: string
    /** 日期 YYYY-MM-DD */
    date: string
    value: number
    note?: string
}

/** 复诊日程 */
export interface Appointment {
    id: string
    diseaseId: string
    /** 日期 YYYY-MM-DD */
    date: string
    /** 时间 HH:mm（可选） */
    time?: string
    hospital?: string
    doctor?: string
    purpose: string
    completed: boolean
    note?: string
}

/** 应用数据汇总 —— 持久化到 localStorage（key = health-tracker-data） */
export interface AppData {
    userProfile?: UserProfile
    diseases: Disease[]
    medications: Medication[]
    medicationLogs: MedicationLog[]
    healthIndicators: HealthIndicator[]
    healthRecords: HealthRecord[]
    appointments: Appointment[]
    initialized: boolean
}

/** API 通用响应包装（用于后端对接时统一错误处理） */
export interface ApiResult<T> {
    code: number
    data: T
    message?: string
}
