import { onBeforeUnmount, onMounted, ref, watch } from 'vue'
import { useTimeoutFn } from '@vueuse/core'

import type { Medication } from '@/lib/types'
import { useAppData } from './useAppData'

/**
 * 基于 Web Notification 的用药提醒。
 *
 * - 每分钟检查一次当前时间是否匹配任何活跃药物的 reminderTime（HH:mm）。
 * - 浏览器需要先获得 Notification.permission === 'granted'。
 * - 通过 ref 暴露当前权限与请求函数，组件在 onUnmounted 自动清理。
 */
export function useReminders() {
    const permission = ref<NotificationPermission>(
        typeof Notification !== 'undefined' ? Notification.permission : 'default',
    )

    const { appData } = useAppData()

    let notifiedKey: string | null = null

    async function requestPermission(): Promise<NotificationPermission> {
        if (typeof Notification === 'undefined') return 'denied'
        if (Notification.permission === 'granted') {
            permission.value = 'granted'
            return 'granted'
        }
        if (Notification.permission === 'denied') {
            permission.value = 'denied'
            return 'denied'
        }
        const result = await Notification.requestPermission()
        permission.value = result
        return result
    }

    function fire(med: Medication): void {
        if (typeof Notification === 'undefined') return
        if (permission.value !== 'granted') return
        try {
            new Notification('该吃药啦 💊', {
                body: `${med.name} · ${med.dosage} · ${med.frequency}`,
                tag: med.id,
                icon: '/favicon.ico',
            })
        } catch {
            // 部分浏览器在用户未交互上下文里会抛错，吞掉
        }
    }

    function check(): void {
        const now = new Date()
        const hh = String(now.getHours()).padStart(2, '0')
        const mm = String(now.getMinutes()).padStart(2, '0')
        const cur = `${hh}:${mm}`
        // 同分钟只触发一次
        if (notifiedKey === cur) return
        for (const m of appData.value.medications) {
            if (m.isActive && m.reminderTime === cur) {
                fire(m)
                notifiedKey = cur
                return
            }
        }
    }

    let timer: ReturnType<typeof setInterval> | null = null

    onMounted(() => {
        check()
        timer = setInterval(check, 30 * 1000)
    })

    onBeforeUnmount(() => {
        if (timer) {
            clearInterval(timer)
            timer = null
        }
    })

    // 用户切换药物时重置去重键
    watch(
        () => appData.value.medications.map((m) => m.reminderTime).join(','),
        () => {
            notifiedKey = null
        },
    )

    // 使用 useTimeoutFn 仅仅是占位以避免未使用警告（实际不需要）
    void useTimeoutFn

    return { permission, requestPermission }
}
