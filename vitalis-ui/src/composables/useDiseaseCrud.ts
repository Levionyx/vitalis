import { useAppDataStore } from '@/stores/appData'
import { useHealthService } from '@/services'
import type { Disease } from '@/lib/types'

export interface DiseaseInput {
    name: string
    description?: string
}

/**
 * 病种 CRUD —— HTTP 实现。
 *
 * <p>所有写操作都先调后端,再用后端返回值同步 store。
 * 删除走级联(SQL FK ON DELETE CASCADE 自动清理关联表)。
 */
export function useDiseaseCrud() {
    const store = useAppDataStore()
    const svc = useHealthService()

    /** 拉列表(初始化时调用) */
    async function refresh(): Promise<Disease[]> {
        const list = await svc.diseaseList()
        store.appData.diseases = list
        return list
    }

    /** 创建 */
    async function add(input: DiseaseInput): Promise<Disease> {
        const created = await svc.diseaseCreate({
            name: input.name.trim(),
            description: input.description?.trim(),
        })
        store.appData.diseases.push(created)
        return created
    }

    /** 更新 */
    async function update(id: string, patch: Partial<DiseaseInput>): Promise<Disease> {
        const updated = await svc.diseaseUpdate(id, {
            name: patch.name?.trim(),
            description: patch.description?.trim(),
        })
        const idx = store.appData.diseases.findIndex((d) => d.id === id)
        if (idx !== -1) {
            store.appData.diseases[idx] = updated
        }
        return updated
    }

    /**
     * 删除(级联清理)。
     *
     * <p>后端 FK ON DELETE CASCADE 自动清理 medications / healthIndicators /
     * appointments / medicationLogs / healthRecords。
     * 前端 store 也要同步删除这些,否则 UI 看到"幽灵数据"。
     */
    async function remove(id: string): Promise<void> {
        await svc.diseaseRemove(id)

        // 找出要级联删的子 id
        const medIds = new Set(
            store.appData.medications.filter((m) => m.diseaseId === id).map((m) => m.id),
        )
        const indIds = new Set(
            store.appData.healthIndicators.filter((i) => i.diseaseId === id).map((i) => i.id),
        )

        // 同步 store
        store.appData.diseases = store.appData.diseases.filter((d) => d.id !== id)
        store.appData.medications = store.appData.medications.filter((m) => m.diseaseId !== id)
        store.appData.healthIndicators = store.appData.healthIndicators.filter(
            (i) => i.diseaseId !== id,
        )
        store.appData.appointments = store.appData.appointments.filter((a) => a.diseaseId !== id)
        store.appData.medicationLogs = store.appData.medicationLogs.filter(
            (l) => !medIds.has(l.medicationId),
        )
        store.appData.healthRecords = store.appData.healthRecords.filter(
            (r) => !indIds.has(r.indicatorId),
        )
    }

    return { refresh, add, update, remove }
}
