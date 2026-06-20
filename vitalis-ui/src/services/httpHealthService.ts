/**
 * HTTP 实现 —— 骨架版本，等待后端就绪后启用。
 *
 * 使用方式：在 src/services/index.ts 中通过环境变量切换。
 */
import type { HttpClient } from '@/api/httpClient'
import { uploadFile } from '@/api/upload'
import type {
    Appointment,
    Disease,
    HealthIndicator,
    HealthRecord,
    Medication,
    MedicationLog,
    UserProfile,
} from '@/lib/types'
import type {
    AppointmentInput,
    DiseaseInput,
    HealthService,
    IndicatorInput,
    MedicationInput,
    ProfileUpdateInput,
    RecordInput,
    AuthRegisterInput,
} from './types'

export function createHttpHealthService(http: HttpClient): HealthService {
    return {
        // ========== Auth ==========
        async current() {
            return http.get<UserProfile | null>('/me')
        },
        async register(input: AuthRegisterInput) {
            return http.post<{ user: UserProfile; accessToken: string; refreshToken: string }>(
                '/auth/register',
                input,
            )
        },
        async login(input: { nickname: string; password: string }) {
            return http.post<{ user: UserProfile; accessToken: string; refreshToken: string }>(
                '/auth/login',
                input,
            )
        },
        async updateProfile(input: ProfileUpdateInput) {
            return http.put<UserProfile>('/me', input)
        },
        async uploadAvatar(file: File) {
            // multipart 上传:用 lib/upload.ts 的 axios 实例
            return uploadFile<UserProfile>('/me/avatar', file)
        },
        async verifyPassword(password) {
            return http.post<{ ok: boolean }>('/me/verify-password', { password }).then((r) => r.ok)
        },
        async logout() {
            await http.post<void>('/auth/logout')
        },

        // ========== Disease ==========
        async diseaseList() {
            return http.get<Disease[]>('/diseases')
        },
        async diseaseCreate(input: DiseaseInput) {
            return http.post<Disease>('/diseases', input)
        },
        async diseaseUpdate(id, patch) {
            return http.put<Disease>(`/diseases/${id}`, patch)
        },
        async diseaseRemove(id) {
            await http.del<void>(`/diseases/${id}`)
        },

        // ========== Medication ==========
        async medicationList() {
            return http.get<Medication[]>('/medications')
        },
        async medicationListByDisease(diseaseId) {
            return http.get<Medication[]>(`/diseases/${diseaseId}/medications`)
        },
        async medicationCreate(input: MedicationInput) {
            return http.post<Medication>('/medications', input)
        },
        async medicationUpdate(id, patch) {
            return http.put<Medication>(`/medications/${id}`, patch)
        },
        async medicationRemove(id) {
            await http.del<void>(`/medications/${id}`)
        },

        // ========== MedicationLog ==========
        async logList() {
            return http.get<MedicationLog[]>('/medication-logs')
        },
        async logListByRange(from, to) {
            return http.get<MedicationLog[]>(`/medication-logs?from=${from}&to=${to}`)
        },
        async logToggle(medicationId, date) {
            // 后端一次返回 {log, medication},前端不再二次请求
            return http.post<{ log: MedicationLog | null; medication: Medication | null }>(
                `/medications/${medicationId}/logs/toggle`,
                { date },
            )
        },
        async logRemove(id) {
            await http.del<void>(`/medication-logs/${id}`)
        },

        // ========== Indicator ==========
        async indicatorList() {
            return http.get<HealthIndicator[]>('/indicators')
        },
        async indicatorListByDisease(diseaseId) {
            return http.get<HealthIndicator[]>(`/diseases/${diseaseId}/indicators`)
        },
        async indicatorCreate(input: IndicatorInput) {
            return http.post<HealthIndicator>('/indicators', input)
        },
        async indicatorUpdate(id, patch) {
            return http.put<HealthIndicator>(`/indicators/${id}`, patch)
        },
        async indicatorRemove(id) {
            await http.del<void>(`/indicators/${id}`)
        },

        // ========== Record ==========
        async recordList() {
            return http.get<HealthRecord[]>('/records')
        },
        async recordListByIndicator(indicatorId) {
            return http.get<HealthRecord[]>(`/indicators/${indicatorId}/records`)
        },
        async recordCreate(input: RecordInput) {
            return http.post<HealthRecord>('/records', input)
        },
        async recordRemove(id) {
            await http.del<void>(`/records/${id}`)
        },

        // ========== Appointment ==========
        async appointmentList() {
            return http.get<Appointment[]>('/appointments')
        },
        async appointmentCreate(input: AppointmentInput) {
            return http.post<Appointment>('/appointments', input)
        },
        async appointmentUpdate(id, patch) {
            return http.put<Appointment>(`/appointments/${id}`, patch)
        },
        async appointmentRemove(id) {
            await http.del<void>(`/appointments/${id}`)
        },

        // ========== Backup ==========
        async exportAll() {
            return http.get<unknown>('/backup')
        },
        async importAll(data) {
            await http.post<void>('/backup/import', data)
        },
        async resetAll() {
            await http.post<void>('/backup/reset')
        },
    }
}
