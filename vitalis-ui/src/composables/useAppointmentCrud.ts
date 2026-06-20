import { useAppDataStore } from '@/stores/appData'
import { useHealthService } from '@/services'
import type { Appointment } from '@/lib/types'

export interface AppointmentInput {
    diseaseId: string
    date: string // YYYY-MM-DD
    time?: string
    hospital?: string
    doctor?: string
    purpose: string
    completed?: boolean
    note?: string
}

/**
 * 复诊日程 CRUD —— HTTP 实现。
 */
export function useAppointmentCrud() {
    const store = useAppDataStore()
    const svc = useHealthService()

    async function refresh(): Promise<Appointment[]> {
        const list = await svc.appointmentList()
        store.appData.appointments = list
        return list
    }

    async function add(input: AppointmentInput): Promise<Appointment> {
        const created = await svc.appointmentCreate({
            diseaseId: input.diseaseId,
            date: input.date,
            time: input.time,
            hospital: input.hospital?.trim(),
            doctor: input.doctor?.trim(),
            purpose: input.purpose.trim(),
            completed: input.completed ?? false,
            note: input.note?.trim(),
        })
        store.appData.appointments.push(created)
        return created
    }

    async function update(id: string, patch: Partial<AppointmentInput>): Promise<Appointment> {
        const updated = await svc.appointmentUpdate(id, {
            date: patch.date,
            time: patch.time,
            hospital: patch.hospital?.trim(),
            doctor: patch.doctor?.trim(),
            purpose: patch.purpose?.trim(),
            completed: patch.completed,
            note: patch.note?.trim(),
        })
        const idx = store.appData.appointments.findIndex((a) => a.id === id)
        if (idx !== -1) store.appData.appointments[idx] = updated
        return updated
    }

    async function remove(id: string): Promise<void> {
        await svc.appointmentRemove(id)
        store.appData.appointments = store.appData.appointments.filter((a) => a.id !== id)
    }

    return { refresh, add, update, remove }
}
