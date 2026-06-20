<script setup lang="ts">
import { computed } from 'vue'
import { useRoute, RouterLink, RouterView } from 'vue-router'
import { useSessionStorage } from '@vueuse/core'
import { Home, Pill, Activity, CalendarDays, User } from 'lucide-vue-next'

import AuthView from '@/views/AuthView.vue'
import { useReminders } from '@/composables/useReminders'
import { useDiseaseCrud } from '@/composables/useDiseaseCrud'
import { useMedicationCrud } from '@/composables/useMedicationCrud'
import { useIndicatorCrud } from '@/composables/useIndicatorCrud'
import { useAppointmentCrud } from '@/composables/useAppointmentCrud'
import { useRecordCrud } from '@/composables/useRecordCrud'
import { useMedicationLogCrud } from '@/composables/useMedicationLogCrud'
import { toast } from 'vue-sonner'

const route = useRoute()
const isLoggedIn = useSessionStorage<boolean>('logged-in', false)
const diseaseCrud = useDiseaseCrud()
const medCrud = useMedicationCrud()
const indCrud = useIndicatorCrud()
const apptCrud = useAppointmentCrud()
const recCrud = useRecordCrud()
const logCrud = useMedicationLogCrud()

const tabs = [
    { name: 'home', label: '首页', icon: Home },
    { name: 'medication', label: '用药', icon: Pill },
    { name: 'indicators', label: '指标', icon: Activity },
    { name: 'appointments', label: '复诊', icon: CalendarDays },
    { name: 'profile', label: '我的', icon: User },
] as const

const activeName = computed(() => (route.name === 'settings' ? 'profile' : (route.name as string)))

/** 登录 / 注册 / 静默刷新后,从后端拉业务数据 */
async function loadAllData() {
    try {
        await Promise.all([
            diseaseCrud.refresh(),
            medCrud.refresh(),
            indCrud.refresh(),
            apptCrud.refresh(),
            recCrud.refresh(),
            logCrud.refresh(),
        ])
        // 后续继续加:backup
    } catch (err) {
        console.error('[loadAllData] error', err)
        toast.error('数据加载失败,请检查网络')
    }
}

function onLoginSuccess() {
    isLoggedIn.value = true
    // 登录成功 → 清掉旧的 localStorage 数据,避免脏数据污染 computed
    // (切换到 HTTP 模式后,本地缓存的旧 medicationLogs 可能含 null/脏字段,
    //  会让 HomeView 的 filter(l => l.date === today) 抛错)
    try {
        localStorage.removeItem('health-tracker-data')
    } catch {
        // ignore
    }
    loadAllData()
}

// 启动全局用药提醒
useReminders()
</script>

<template>
    <AuthView v-if="!isLoggedIn" @login-success="onLoginSuccess" />
    <template v-else>
        <main class="min-h-screen pb-24 overflow-y-auto max-w-lg mx-auto bg-background">
            <RouterView />
        </main>
        <nav
            class="fixed inset-x-0 bottom-0 z-40 border-t bg-background/95 backdrop-blur supports-[backdrop-filter]:bg-background/80 safe-bottom"
        >
            <ul class="flex max-w-lg mx-auto">
                <li v-for="t in tabs" :key="t.name" class="flex-1">
                    <RouterLink
                        :to="{ name: t.name }"
                        class="flex flex-col items-center gap-1 py-2.5 transition-colors"
                        :class="
                            activeName === t.name
                                ? 'text-primary'
                                : 'text-muted-foreground hover:text-foreground'
                        "
                    >
                        <component
                            :is="t.icon"
                            :class="[
                                'size-5 transition-transform',
                                activeName === t.name && 'scale-110 stroke-[2.5]',
                            ]"
                        />
                        <span
                            class="text-[11px] font-medium"
                            :class="activeName === t.name ? 'text-primary' : ''"
                        >
                            {{ t.label }}
                        </span>
                    </RouterLink>
                </li>
            </ul>
            <div class="h-[env(safe-area-inset-bottom)]" />
        </nav>
    </template>
</template>
