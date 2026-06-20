import { useAppDataStore } from '@/stores/appData'
import { useHealthService } from '@/services'
import type { HealthIndicator } from '@/lib/types'

export interface IndicatorInput {
    diseaseId: string
    name: string
    unit: string
    normalMin?: number
    normalMax?: number
    description?: string
}

/**
 * 检测指标 CRUD —— HTTP 实现。
 */
export function useIndicatorCrud() {
    const store = useAppDataStore()
    const svc = useHealthService()

    async function refresh(diseaseId?: string): Promise<HealthIndicator[]> {
        const list = diseaseId
            ? await svc.indicatorListByDisease(diseaseId)
            : await svc.indicatorList()
        if (diseaseId) {
            store.appData.healthIndicators = [
                ...store.appData.healthIndicators.filter((i) => i.diseaseId !== diseaseId),
                ...list,
            ]
        } else {
            store.appData.healthIndicators = list
        }
        return list
    }

    async function add(input: IndicatorInput): Promise<HealthIndicator> {
        const created = await svc.indicatorCreate({
            diseaseId: input.diseaseId,
            name: input.name.trim(),
            unit: input.unit.trim(),
            normalMin: input.normalMin,
            normalMax: input.normalMax,
            description: input.description?.trim() ?? '',
        })
        store.appData.healthIndicators.push(created)
        return created
    }

    async function update(id: string, patch: Partial<IndicatorInput>): Promise<HealthIndicator> {
        const updated = await svc.indicatorUpdate(id, {
            name: patch.name?.trim(),
            unit: patch.unit?.trim(),
            normalMin: patch.normalMin,
            normalMax: patch.normalMax,
            description: patch.description?.trim(),
        })
        const idx = store.appData.healthIndicators.findIndex((i) => i.id === id)
        if (idx !== -1) store.appData.healthIndicators[idx] = updated
        return updated
    }

    async function remove(id: string): Promise<void> {
        await svc.indicatorRemove(id)
        store.appData.healthIndicators = store.appData.healthIndicators.filter((i) => i.id !== id)
        store.appData.healthRecords = store.appData.healthRecords.filter(
            (r) => r.indicatorId !== id,
        )
    }

    return { refresh, add, update, remove }
}
