/**
 * 基于 localStorage + Pinia store 的本地实现。
 *
 * 这是当前默认的 HealthService 实现（无后端）。
 * 操作 Pinia 的 appData（响应式对象），useStorage 会自动同步到 localStorage。
 */
import { useAppDataStore } from '@/stores/appData'
import { newId } from '@/lib/presets'
import { sha256 } from '@/lib/hash'
import { format } from 'date-fns'

import type { HealthService } from './types'
import type {
    Appointment,
    Disease,
    HealthIndicator,
    HealthRecord,
    Medication,
    MedicationLog,
    UserProfile,
} from '@/lib/types'

function s() {
    return useAppDataStore()
}

/** 把 Blob/File 转 base64 dataURL —— 给本地头像存储用 */
function blobToBase64(blob: Blob): Promise<string> {
    return new Promise((resolve, reject) => {
        const reader = new FileReader()
        reader.onload = () => resolve(reader.result as string)
        reader.onerror = () => reject(reader.error ?? new Error('图片读取失败'))
        reader.readAsDataURL(blob)
    })
}

export const localHealthService: HealthService = {
    // ============== Auth ==============
    async current() {
        return s().appData.userProfile ?? null
    },
    async register(input) {
        const hashed = await sha256(input.password)
        const profile: UserProfile = {
            id: newId('user'),
            nickname: input.nickname.trim(),
            password: hashed,
            avatar: input.avatar,
            createdAt: new Date().toISOString(),
        }
        s().appData.userProfile = profile
        return {
            user: profile,
            accessToken: 'local-no-token',
            refreshToken: 'local-no-token',
        }
    },
    async updateProfile(input) {
        const cur = s().appData.userProfile
        const hashed = input.password ? await sha256(input.password) : (cur?.password ?? '')
        const next: UserProfile = {
            id: cur?.id ?? newId('user'),
            nickname: input.nickname?.trim() ?? cur?.nickname ?? '',
            password: hashed,
            avatar: input.avatar ?? cur?.avatar,
            createdAt: cur?.createdAt ?? new Date().toISOString(),
        }
        s().appData.userProfile = next
        return next
    },
    async uploadAvatar(file) {
        const cur = s().appData.userProfile
        if (!cur) throw new Error('未登录,无法上传头像')
        const base64 = await blobToBase64(file)
        const next: UserProfile = { ...cur, avatar: base64 }
        s().appData.userProfile = next
        return next
    },
    async verifyPassword(password) {
        const cur = s().appData.userProfile
        if (!cur) return false
        return (await sha256(password)) === cur.password
    },
    async login(input) {
        // 本地"登录":仅校验密码,不存在则当注册处理
        const cur = s().appData.userProfile
        if (cur && cur.nickname === input.nickname.trim()) {
            const ok = (await sha256(input.password)) === cur.password
            if (!ok) throw new Error('密码错误')
            return {
                user: cur,
                accessToken: 'local-no-token',
                refreshToken: 'local-no-token',
            }
        }
        // 没有档案就走 register
        return localHealthService.register({ nickname: input.nickname, password: input.password })
    },
    async logout() {
        sessionStorage.removeItem('logged-in')
    },

    // ============== Disease ==============
    async diseaseList() {
        return [...s().appData.diseases]
    },
    async diseaseCreate(input) {
        const d: Disease = {
            id: newId('disease'),
            name: input.name.trim(),
            description: input.description?.trim(),
            createdAt: new Date().toISOString(),
        }
        s().appData.diseases.push(d)
        return d
    },
    async diseaseUpdate(id, patch) {
        const idx = s().appData.diseases.findIndex((d) => d.id === id)
        if (idx === -1) throw new Error('Disease not found')
        const cur = s().appData.diseases[idx]!
        const next: Disease = {
            ...cur,
            name: patch.name?.trim() ?? cur.name,
            description: patch.description?.trim() ?? cur.description,
        }
        s().appData.diseases[idx] = next
        return next
    },
    async diseaseRemove(id) {
        const medIds = s()
            .appData.medications.filter((m) => m.diseaseId === id)
            .map((m) => m.id)
        const indIds = s()
            .appData.healthIndicators.filter((i) => i.diseaseId === id)
            .map((i) => i.id)
        s().appData.diseases = s().appData.diseases.filter((d) => d.id !== id)
        s().appData.medications = s().appData.medications.filter((m) => m.diseaseId !== id)
        s().appData.healthIndicators = s().appData.healthIndicators.filter(
            (i) => i.diseaseId !== id,
        )
        s().appData.appointments = s().appData.appointments.filter((a) => a.diseaseId !== id)
        if (medIds.length) {
            const set = new Set(medIds)
            s().appData.medicationLogs = s().appData.medicationLogs.filter(
                (l) => !set.has(l.medicationId),
            )
        }
        if (indIds.length) {
            const set = new Set(indIds)
            s().appData.healthRecords = s().appData.healthRecords.filter(
                (r) => !set.has(r.indicatorId),
            )
        }
    },

    // ============== Medication ==============
    async medicationList() {
        return [...s().appData.medications]
    },
    async medicationListByDisease(diseaseId) {
        return s().appData.medications.filter((m) => m.diseaseId === diseaseId)
    },
    async medicationCreate(input) {
        const m: Medication = {
            ...input,
            id: newId('med'),
            createdAt: new Date().toISOString(),
        }
        s().appData.medications.push(m)
        return m
    },
    async medicationUpdate(id, patch) {
        const idx = s().appData.medications.findIndex((m) => m.id === id)
        if (idx === -1) throw new Error('Medication not found')
        const cur = s().appData.medications[idx]!
        s().appData.medications[idx] = { ...cur, ...patch }
        return s().appData.medications[idx]!
    },
    async medicationRemove(id) {
        s().appData.medications = s().appData.medications.filter((m) => m.id !== id)
        s().appData.medicationLogs = s().appData.medicationLogs.filter((l) => l.medicationId !== id)
    },

    // ============== MedicationLog ==============
    async logList() {
        return [...s().appData.medicationLogs]
    },
    async logListByRange(from, to) {
        return s().appData.medicationLogs.filter((l) => l.date >= from && l.date <= to)
    },
    async logToggle(
        medicationId,
        date,
    ): Promise<{ log: MedicationLog | null; medication: Medication | null }> {
        const med = s().appData.medications.find((m) => m.id === medicationId)
        if (!med) return { log: null, medication: null }
        const idx = s().appData.medicationLogs.findIndex(
            (l) => l.medicationId === medicationId && l.date === date,
        )
        if (idx >= 0) {
            const ex = s().appData.medicationLogs[idx]!
            if (ex.taken) {
                s().appData.medicationLogs.splice(idx, 1)
                med.stock = Math.min(med.stock + 1, Number.MAX_SAFE_INTEGER)
                return { log: null, medication: med }
            } else {
                const next: MedicationLog = {
                    ...ex,
                    taken: true,
                    takenAt: format(new Date(), 'HH:mm'),
                }
                s().appData.medicationLogs[idx] = next
                med.stock = Math.max(0, med.stock - 1)
                return { log: next, medication: med }
            }
        }
        const log: MedicationLog = {
            id: newId('log'),
            medicationId,
            date,
            taken: true,
            takenAt: format(new Date(), 'HH:mm'),
        }
        s().appData.medicationLogs.push(log)
        med.stock = Math.max(0, med.stock - 1)
        return { log, medication: med }
    },
    async logRemove(id) {
        s().appData.medicationLogs = s().appData.medicationLogs.filter((l) => l.id !== id)
    },

    // ============== Indicator ==============
    async indicatorList() {
        return [...s().appData.healthIndicators]
    },
    async indicatorListByDisease(diseaseId) {
        return s().appData.healthIndicators.filter((i) => i.diseaseId === diseaseId)
    },
    async indicatorCreate(input) {
        const i: HealthIndicator = { ...input, id: newId('ind') }
        s().appData.healthIndicators.push(i)
        return i
    },
    async indicatorUpdate(id, patch) {
        const idx = s().appData.healthIndicators.findIndex((i) => i.id === id)
        if (idx === -1) throw new Error('Indicator not found')
        const cur = s().appData.healthIndicators[idx]!
        s().appData.healthIndicators[idx] = { ...cur, ...patch }
        return s().appData.healthIndicators[idx]!
    },
    async indicatorRemove(id) {
        s().appData.healthIndicators = s().appData.healthIndicators.filter((i) => i.id !== id)
        s().appData.healthRecords = s().appData.healthRecords.filter((r) => r.indicatorId !== id)
    },

    // ============== Record ==============
    async recordList() {
        return [...s().appData.healthRecords]
    },
    async recordListByIndicator(indicatorId) {
        return s().appData.healthRecords.filter((r) => r.indicatorId === indicatorId)
    },
    async recordCreate(input) {
        const r: HealthRecord = { ...input, id: newId('rec') }
        s().appData.healthRecords.push(r)
        return r
    },
    async recordRemove(id) {
        s().appData.healthRecords = s().appData.healthRecords.filter((r) => r.id !== id)
    },

    // ============== Appointment ==============
    async appointmentList() {
        return [...s().appData.appointments]
    },
    async appointmentCreate(input) {
        const a: Appointment = { ...input, id: newId('apt') }
        s().appData.appointments.push(a)
        return a
    },
    async appointmentUpdate(id, patch) {
        const idx = s().appData.appointments.findIndex((a) => a.id === id)
        if (idx === -1) throw new Error('Appointment not found')
        const cur = s().appData.appointments[idx]!
        s().appData.appointments[idx] = { ...cur, ...patch }
        return s().appData.appointments[idx]!
    },
    async appointmentRemove(id) {
        s().appData.appointments = s().appData.appointments.filter((a) => a.id !== id)
    },

    // ============== Backup ==============
    async exportAll() {
        return JSON.parse(s().exportData())
    },
    async importAll(data) {
        const json = JSON.stringify(data)
        const r = s().importData(json)
        if (!r.ok) throw new Error(r.error)
    },
    async resetAll() {
        s().resetAllData()
    },
}
