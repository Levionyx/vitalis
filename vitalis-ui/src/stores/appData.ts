import { defineStore } from 'pinia'
import { useStorage } from '@vueuse/core'
import { z } from 'zod'

import type { AppData } from '@/lib/types'
import { createInitialAppData } from '@/lib/presets'

/** localStorage 存储键 */
export const STORAGE_KEY = 'health-tracker-data'

/**
 * 完整 AppData 的 zod schema。
 * 用于 importData 时校验外部 JSON 的结构合法性。
 */
const medicationLogSchema = z.object({
    id: z.string(),
    medicationId: z.string(),
    date: z.string(),
    taken: z.boolean(),
    takenAt: z.string().optional(),
    note: z.string().optional(),
})

const medicationSchema = z.object({
    id: z.string(),
    diseaseId: z.string(),
    name: z.string().min(1),
    dosage: z.string(),
    frequency: z.string(),
    reminderTime: z.string().optional(),
    stock: z.number().int().nonnegative(),
    stockWarningLevel: z.number().int().nonnegative(),
    isActive: z.boolean(),
    createdAt: z.string(),
})

const diseaseSchema = z.object({
    id: z.string(),
    name: z.string().min(1),
    description: z.string().optional(),
    createdAt: z.string(),
})

const indicatorSchema = z.object({
    id: z.string(),
    diseaseId: z.string(),
    name: z.string().min(1),
    unit: z.string(),
    normalMin: z.number().optional(),
    normalMax: z.number().optional(),
    description: z.string().optional(),
})

const recordSchema = z.object({
    id: z.string(),
    indicatorId: z.string(),
    date: z.string(),
    value: z.number(),
    note: z.string().optional(),
})

const appointmentSchema = z.object({
    id: z.string(),
    diseaseId: z.string(),
    date: z.string(),
    time: z.string().optional(),
    hospital: z.string().optional(),
    doctor: z.string().optional(),
    purpose: z.string(),
    completed: z.boolean(),
    note: z.string().optional(),
})

const profileSchema = z.object({
    id: z.string(),
    nickname: z.string().min(1),
    password: z.string().min(1),
    avatar: z.string().optional(),
    createdAt: z.string(),
})

const appDataSchema = z.object({
    userProfile: profileSchema.optional(),
    diseases: z.array(diseaseSchema),
    medications: z.array(medicationSchema),
    medicationLogs: z.array(medicationLogSchema),
    healthIndicators: z.array(indicatorSchema),
    healthRecords: z.array(recordSchema),
    appointments: z.array(appointmentSchema),
    initialized: z.boolean(),
})

/**
 * 全局应用数据 store。
 *
 * 内部使用 useStorage 让 ref 自动同步到 localStorage（跨 Tab 同步通过 storage 事件）。
 * 业务组件通过 storeToRefs 取 appData，再通过 composables 触发修改。
 */
export const useAppDataStore = defineStore('healthData', () => {
    const appData = useStorage<AppData>(STORAGE_KEY, createInitialAppData(), localStorage, {
        mergeDefaults: true,
    })

    // 首次未初始化时写入预设模板
    if (!appData.value.initialized) {
        appData.value = { ...createInitialAppData(), initialized: true }
    }

    /** 恢复出厂状态 */
    function resetAllData(): void {
        appData.value = { ...createInitialAppData(), initialized: true }
    }

    /** 导出为 JSON 字符串 */
    function exportData(): string {
        return JSON.stringify(appData.value, null, 2)
    }

    /** 从 JSON 字符串恢复；返回是否成功 */
    function importData(jsonStr: string): { ok: true } | { ok: false; error: string } {
        try {
            const parsed = JSON.parse(jsonStr)
            const validated = appDataSchema.safeParse(parsed)
            if (!validated.success) {
                return { ok: false, error: validated.error.issues.map((i) => i.message).join('; ') }
            }
            appData.value = { ...validated.data, initialized: true }
            return { ok: true }
        } catch (e) {
            return { ok: false, error: (e as Error).message }
        }
    }

    return { appData, resetAllData, exportData, importData }
})
