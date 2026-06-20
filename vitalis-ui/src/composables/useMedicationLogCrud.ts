import { useAppDataStore } from '@/stores/appData'
import { useHealthService } from '@/services'
import type { Medication, MedicationLog } from '@/lib/types'

/**
 * 用药打卡 —— HTTP 实现。
 *
 * <p>防重复点击:
 * <ol>
 *   <li>前端 in-flight 锁(同 medication+date 同一时刻只发一个请求)</li>
 *   <li>DB 唯一约束 (medication_id, log_date) 兜底(并发 INSERT 必有一个失败)</li>
 * </ol>
 */
export function useMedicationLogCrud() {
    const store = useAppDataStore()
    const svc = useHealthService()

    /** in-flight 锁:防止同一药物同一日期的并发 toggle */
    const inflight = new Set<string>()

    /** 检查是否正在进行 toggle */
    function isToggling(medicationId: string, date: string): boolean {
        return inflight.has(`${medicationId}__${date}`)
    }

    async function refresh(): Promise<MedicationLog[]> {
        const list = await svc.logList()
        store.appData.medicationLogs = list
        return list
    }

    /**
     * Toggle 用药打卡(同 medication+date 同时刻只发一个请求)。
     *
     * @returns 新日志(取消时为 null)+ 更新后的 medication
     */
    async function toggle(
        medicationId: string,
        date: string,
    ): Promise<{ log: MedicationLog | null; medication: Medication | null }> {
        const key = `${medicationId}__${date}`
        if (inflight.has(key)) {
            // 已在进行中,直接拒绝(并发请求)
            console.warn('[toggle] duplicate click ignored:', key)
            return { log: null, medication: null }
        }
        inflight.add(key)
        try {
            const res = (await svc.logToggle(medicationId, date)) as unknown as {
                log: MedicationLog | null
                medication: Medication | null
            }

            // 同步 store:日志
            const idx = store.appData.medicationLogs.findIndex(
                (l) => l.medicationId === medicationId && l.date === date,
            )
            if (res.log === null) {
                if (idx !== -1) store.appData.medicationLogs.splice(idx, 1)
            } else if (idx === -1) {
                store.appData.medicationLogs.push(res.log)
            } else {
                store.appData.medicationLogs[idx] = res.log
            }

            // 同步 store:药物
            if (res.medication) {
                const mi = store.appData.medications.findIndex((m) => m.id === medicationId)
                if (mi !== -1) {
                    store.appData.medications[mi] = res.medication
                }
            }

            return res
        } finally {
            inflight.delete(key)
        }
    }

    async function remove(id: string): Promise<void> {
        await svc.logRemove(id)
        store.appData.medicationLogs = store.appData.medicationLogs.filter((l) => l.id !== id)
    }

    return { refresh, toggle, remove, isToggling }
}
