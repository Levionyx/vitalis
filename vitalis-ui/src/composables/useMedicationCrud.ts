import { useAppDataStore } from '@/stores/appData'
import { useHealthService } from '@/services'
import type { Medication } from '@/lib/types'

export interface MedicationInput {
    diseaseId: string
    name: string
    dosage?: string
    frequency?: string
    reminderTime?: string
    stock?: number
    stockWarningLevel?: number
    isActive?: boolean
}

/**
 * 药物 CRUD —— HTTP 实现。
 *
 * <p>删除走级联(SQL FK ON DELETE CASCADE 自动清理 medication_logs)。
 */
export function useMedicationCrud() {
    const store = useAppDataStore()
    const svc = useHealthService()

    /** 拉列表(可选按 diseaseId 过滤) */
    async function refresh(diseaseId?: string): Promise<Medication[]> {
        const list = diseaseId
            ? await svc.medicationListByDisease(diseaseId)
            : await svc.medicationList()
        if (diseaseId) {
            // 局部刷新:只替换该 diseaseId 的药物,避免覆盖其他病种
            store.appData.medications = [
                ...store.appData.medications.filter((m) => m.diseaseId !== diseaseId),
                ...list,
            ]
        } else {
            store.appData.medications = list
        }
        return list
    }

    async function add(input: MedicationInput): Promise<Medication> {
        const created = await svc.medicationCreate({
            diseaseId: input.diseaseId,
            name: input.name.trim(),
            dosage: input.dosage?.trim() ?? '',
            frequency: input.frequency?.trim() ?? '',
            reminderTime: input.reminderTime?.trim(),
            stock: input.stock ?? 0,
            stockWarningLevel: input.stockWarningLevel ?? 0,
            isActive: input.isActive ?? true,
        })
        store.appData.medications.push(created)
        return created
    }

    async function update(id: string, patch: Partial<MedicationInput>): Promise<Medication> {
        const updated = await svc.medicationUpdate(id, {
            name: patch.name?.trim(),
            dosage: patch.dosage?.trim(),
            frequency: patch.frequency?.trim(),
            reminderTime: patch.reminderTime?.trim(),
            stock: patch.stock,
            stockWarningLevel: patch.stockWarningLevel,
            isActive: patch.isActive,
        })
        const idx = store.appData.medications.findIndex((m) => m.id === id)
        if (idx !== -1) {
            store.appData.medications[idx] = updated
        }
        return updated
    }

    async function remove(id: string): Promise<void> {
        await svc.medicationRemove(id)
        store.appData.medications = store.appData.medications.filter((m) => m.id !== id)
        store.appData.medicationLogs = store.appData.medicationLogs.filter(
            (l) => l.medicationId !== id,
        )
    }

    return { refresh, add, update, remove }
}
