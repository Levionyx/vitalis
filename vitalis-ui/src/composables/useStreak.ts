import { differenceInCalendarDays, format, parseISO, subDays } from 'date-fns'

import type { Medication, MedicationLog } from '@/lib/types'

/**
 * 计算连续打卡天数。
 *
 * 规则：
 * 1. 以"今天"为起点；若今日未打卡，则从昨天开始统计。
 * 2. 连续 N 天的定义：每个日期（YYYY-MM-DD）下，所有当前活跃药物（isActive=true）都有 taken=true 的 log。
 * 3. 中断条件：某日缺少任一活跃药物的 log，则连续终止。
 *
 * 历史最长连续：以所有 medicationLogs 中每个日期的"完成度"反推得到最长连续段。
 */
export function useStreak(medications: () => Medication[], logs: () => MedicationLog[]) {
    function activeMedications(): Medication[] {
        return medications().filter((m) => m.isActive)
    }

    /** 把 logs 按 date 聚合，并记录该日完成度（完成药物数 / 活跃药物数） */
    function completionMap(): Map<string, { taken: number; required: number }> {
        const map = new Map<string, { taken: number; required: number }>()
        const active = activeMedications()
        if (active.length === 0) return map
        const activeIds = new Set(active.map((m) => m.id))
        const required = activeIds.size

        for (const l of logs()) {
            if (!activeIds.has(l.medicationId)) continue
            const entry = map.get(l.date) ?? { taken: 0, required }
            if (l.taken) entry.taken += 1
            map.set(l.date, entry)
        }
        return map
    }

    /** 当前连续天数 */
    function current(): number {
        const map = completionMap()
        if (map.size === 0) return 0

        let cursor = new Date()
        // 若今日未达成完成度，从昨日开始
        const todayKey = format(cursor, 'yyyy-MM-dd')
        if (!isFullyDone(map.get(todayKey))) {
            cursor = subDays(cursor, 1)
        }

        let count = 0
        while (true) {
            const key = format(cursor, 'yyyy-MM-dd')
            if (!isFullyDone(map.get(key))) break
            count += 1
            cursor = subDays(cursor, 1)
        }
        return count
    }

    /** 历史最长连续天数 */
    function longest(): number {
        const map = completionMap()
        if (map.size === 0) return 0
        const dates = [...map.keys()].sort()
        let max = 0
        let run = 0
        let prev: Date | null = null
        for (const k of dates) {
            const entry = map.get(k)!
            if (!isFullyDone(entry)) {
                run = 0
                prev = null
                continue
            }
            const d = parseISO(k)
            if (prev && differenceInCalendarDays(d, prev) === 1) {
                run += 1
            } else {
                run = 1
            }
            max = Math.max(max, run)
            prev = d
        }
        return max
    }

    /** 本月依从率（百分比 0~100） */
    function monthAdherence(today: Date = new Date()): number {
        const map = completionMap()
        const active = activeMedications()
        if (active.length === 0) return 0

        const y = today.getFullYear()
        const m = today.getMonth()
        const daysInMonth = new Date(y, m + 1, 0).getDate()
        const todayDate = today.getDate()

        let total = 0
        let done = 0
        for (let d = 1; d <= Math.min(daysInMonth, todayDate); d++) {
            const key = format(new Date(y, m, d), 'yyyy-MM-dd')
            const entry = map.get(key)
            if (!entry) continue
            total += entry.required
            done += entry.taken
        }
        if (total === 0) return 0
        return Math.round((done / total) * 100)
    }

    return { current, longest, monthAdherence }
}

function isFullyDone(entry?: { taken: number; required: number }): boolean {
    return !!entry && entry.required > 0 && entry.taken >= entry.required
}
