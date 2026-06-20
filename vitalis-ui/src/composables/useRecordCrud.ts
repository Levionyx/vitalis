import { useAppDataStore } from '@/stores/appData'
import { useHealthService } from '@/services'
import type { HealthRecord } from '@/lib/types'

export interface RecordInput {
    indicatorId: string
    date: string
    value: number
    note?: string
}

/**
 * 检测数值记录 CRUD —— HTTP 实现。
 *
 * <p>注意:本项目无 update 接口(API.md 7 节),有错就删了重录。
 */
export function useRecordCrud() {
    const store = useAppDataStore()
    const svc = useHealthService()

    async function refresh(): Promise<HealthRecord[]> {
        const list = await svc.recordList()
        store.appData.healthRecords = list
        return list
    }

    async function add(input: RecordInput): Promise<HealthRecord> {
        const created = await svc.recordCreate({
            indicatorId: input.indicatorId,
            date: input.date,
            value: input.value,
            note: input.note?.trim(),
        })
        store.appData.healthRecords.push(created)
        return created
    }

    async function remove(id: string): Promise<void> {
        await svc.recordRemove(id)
        store.appData.healthRecords = store.appData.healthRecords.filter((r) => r.id !== id)
    }

    return { refresh, add, remove }
}
