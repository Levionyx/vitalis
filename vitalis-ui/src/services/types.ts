/**
 * 服务层类型契约。
 *
 * 业务组件 / composables 应当只依赖这里的接口，而不是直接 import 任何
 * 具体的 LocalStorage 或 HTTP 实现。这样未来切换到后端服务时，
 * 只需要替换工厂实现（src/services/index.ts）。
 */
import type {
    Appointment,
    Disease,
    HealthIndicator,
    HealthRecord,
    Medication,
    MedicationLog,
    UserProfile,
} from '@/lib/types'

// ============== 输入 DTO 类型 ==============
export type AuthRegisterInput = { nickname: string; password: string; avatar?: string }
export type AuthLoginInput = { nickname: string; password: string }
export type ProfileUpdateInput = {
    nickname?: string
    password?: string
    oldPassword?: string
    avatar?: string
}
export type DiseaseInput = { name: string; description?: string }
export type MedicationInput = Omit<Medication, 'id' | 'createdAt'>
export type IndicatorInput = Omit<HealthIndicator, 'id'>
export type RecordInput = Omit<HealthRecord, 'id'>
export type AppointmentInput = Omit<Appointment, 'id'>

/** 鉴权统一响应:user(无密码) + accessToken + refreshToken */
export interface AuthResponseData {
    user: UserProfile
    accessToken: string
    refreshToken: string
}

// ============== 顶层接口（聚合所有能力） ==============
export interface HealthService {
    // -------- Auth --------
    current(): Promise<UserProfile | null>

    register(input: AuthRegisterInput): Promise<AuthResponseData>

    login(input: AuthLoginInput): Promise<AuthResponseData>

    updateProfile(input: ProfileUpdateInput): Promise<UserProfile>

    uploadAvatar(file: Blob): Promise<UserProfile>

    verifyPassword(password: string): Promise<boolean>

    logout(): Promise<void>

    // -------- Disease --------
    diseaseList(): Promise<Disease[]>

    diseaseCreate(input: DiseaseInput): Promise<Disease>

    diseaseUpdate(id: string, patch: Partial<DiseaseInput>): Promise<Disease>

    diseaseRemove(id: string): Promise<void>

    // -------- Medication --------
    medicationList(): Promise<Medication[]>

    medicationListByDisease(diseaseId: string): Promise<Medication[]>

    medicationCreate(input: MedicationInput): Promise<Medication>

    medicationUpdate(id: string, patch: Partial<MedicationInput>): Promise<Medication>

    medicationRemove(id: string): Promise<void>

    // -------- MedicationLog --------
    logList(): Promise<MedicationLog[]>

    logListByRange(from: string, to: string): Promise<MedicationLog[]>

    logToggle(
        medicationId: string,
        date: string,
    ): Promise<{ log: MedicationLog | null; medication: Medication | null }>

    logRemove(id: string): Promise<void>

    // -------- HealthIndicator --------
    indicatorList(): Promise<HealthIndicator[]>

    indicatorListByDisease(diseaseId: string): Promise<HealthIndicator[]>

    indicatorCreate(input: IndicatorInput): Promise<HealthIndicator>

    indicatorUpdate(id: string, patch: Partial<IndicatorInput>): Promise<HealthIndicator>

    indicatorRemove(id: string): Promise<void>

    // -------- HealthRecord --------
    recordList(): Promise<HealthRecord[]>

    recordListByIndicator(indicatorId: string): Promise<HealthRecord[]>

    recordCreate(input: RecordInput): Promise<HealthRecord>

    recordRemove(id: string): Promise<void>

    // -------- Appointment --------
    appointmentList(): Promise<Appointment[]>

    appointmentCreate(input: AppointmentInput): Promise<Appointment>

    appointmentUpdate(id: string, patch: Partial<AppointmentInput>): Promise<Appointment>

    appointmentRemove(id: string): Promise<void>

    // -------- Backup --------
    exportAll(): Promise<unknown>

    importAll(data: unknown): Promise<void>

    resetAll(): Promise<void>
}
