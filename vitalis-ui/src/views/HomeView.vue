<script setup lang="ts">
import { computed } from 'vue'
import { useRouter } from 'vue-router'
import { format } from 'date-fns'
import { Pill, Activity, CalendarDays, Package, ChevronRight, Flame, Bell } from 'lucide-vue-next'

import { Card, CardContent } from '@/components/ui/card'
import { Progress } from '@/components/ui/progress'
import { Badge } from '@/components/ui/badge'
import { Avatar, AvatarImage, AvatarFallback } from '@/components/ui/avatar'
import { Separator } from '@/components/ui/separator'

import { useAppData } from '@/composables/useAppData'
import { useStreak } from '@/composables/useStreak'
import { fmtDate, relativeDate } from '@/lib/format'
import { fullAvatarUrl } from '@/api/upload'

const router = useRouter()
const { appData } = useAppData()

const today = format(new Date(), 'yyyy-MM-dd')

/** 当前用户的完整头像 URL(相对路径拼上后端域名) */
const currentAvatarUrl = computed(() => fullAvatarUrl(appData.value.userProfile?.avatar) ?? '')

const streak = useStreak(
    () => appData.value.medications,
    () => appData.value.medicationLogs,
)

const activeMeds = computed(() => appData.value.medications.filter((m) => m.isActive))
const totalRequired = computed(() => activeMeds.value.length)
const takenToday = computed(() => {
    const set = new Set(
        appData.value.medicationLogs
            .filter((l) => l != null && l.date === today && l.taken)
            .map((l) => l.medicationId),
    )
    return activeMeds.value.filter((m) => set.has(m.id)).length
})
const todayProgress = computed(() =>
    totalRequired.value === 0 ? 0 : Math.round((takenToday.value / totalRequired.value) * 100),
)

const upcomingAppt = computed(() => {
    return appData.value.appointments
        .filter((a) => a != null && !a.completed && a.date >= today)
        .sort((a, b) => a.date.localeCompare(b.date))[0]
})

const lowStockMeds = computed(() =>
    appData.value.medications.filter((m) => m != null && m.stock <= m.stockWarningLevel),
)

function diseaseName(id: string): string {
    return appData.value.diseases.find((d) => d.id === id)?.name ?? '—'
}

function goTo(name: 'medication' | 'indicators' | 'appointments' | 'profile') {
    router.push({ name })
}
</script>

<template>
    <div class="flex flex-col gap-4 px-4 pt-6 pb-4">
        <!-- 顶部问候 -->
        <header class="flex items-center gap-3">
            <Avatar size="md">
                <AvatarImage v-if="currentAvatarUrl" :src="currentAvatarUrl" />
                <AvatarFallback>
                    {{ appData.userProfile?.nickname?.slice(0, 1) ?? '我' }}
                </AvatarFallback>
            </Avatar>
            <div class="flex-1">
                <p class="text-xs text-muted-foreground">{{ fmtDate(new Date()) }}</p>
                <h1 class="text-lg font-semibold leading-tight">
                    你好，{{ appData.userProfile?.nickname ?? '朋友' }}
                </h1>
            </div>
        </header>

        <!-- 今日用药进度 -->
        <Card class="cursor-pointer" @click="goTo('medication')">
            <CardContent class="pt-4 pb-4">
                <div class="flex items-center justify-between mb-2">
                    <div class="flex items-center gap-2">
                        <div
                            class="size-9 rounded-lg bg-primary/10 text-primary flex items-center justify-center"
                        >
                            <Pill class="size-5" />
                        </div>
                        <div>
                            <p class="text-sm font-semibold">今日用药</p>
                            <p class="text-xs text-muted-foreground">
                                {{ takenToday }} / {{ totalRequired }} 已服
                            </p>
                        </div>
                    </div>
                    <ChevronRight class="size-5 text-muted-foreground" />
                </div>
                <Progress :model-value="todayProgress" />
                <p class="mt-2 text-xs text-muted-foreground">
                    <span class="text-foreground font-medium">{{ todayProgress }}%</span>
                    完成度
                </p>
            </CardContent>
        </Card>

        <!-- 连续打卡 -->
        <div class="grid grid-cols-2 gap-3">
            <Card class="cursor-pointer" @click="goTo('medication')">
                <CardContent class="pt-4 pb-4">
                    <div class="flex items-center gap-2 mb-1">
                        <Flame class="size-4 text-warning" />
                        <p class="text-xs text-muted-foreground">当前连续</p>
                    </div>
                    <p class="text-2xl font-bold leading-none">
                        {{ streak.current() }}
                        <span class="text-sm font-normal text-muted-foreground">天</span>
                    </p>
                </CardContent>
            </Card>
            <Card class="cursor-pointer" @click="goTo('medication')">
                <CardContent class="pt-4 pb-4">
                    <div class="flex items-center gap-2 mb-1">
                        <Bell class="size-4 text-primary" />
                        <p class="text-xs text-muted-foreground">历史最长</p>
                    </div>
                    <p class="text-2xl font-bold leading-none">
                        {{ streak.longest() }}
                        <span class="text-sm font-normal text-muted-foreground">天</span>
                    </p>
                </CardContent>
            </Card>
        </div>

        <!-- 近期复诊 -->
        <Card class="cursor-pointer" @click="goTo('appointments')">
            <CardContent class="pt-4 pb-4">
                <div class="flex items-center justify-between mb-2">
                    <div class="flex items-center gap-2">
                        <div
                            class="size-9 rounded-lg bg-primary/10 text-primary flex items-center justify-center"
                        >
                            <CalendarDays class="size-5" />
                        </div>
                        <p class="text-sm font-semibold">近期复诊</p>
                    </div>
                    <ChevronRight class="size-5 text-muted-foreground" />
                </div>
                <template v-if="upcomingAppt">
                    <p class="text-base font-medium">
                        {{ relativeDate(upcomingAppt.date) }}
                        <span v-if="upcomingAppt.time" class="text-muted-foreground text-sm">
                            · {{ upcomingAppt.time }}
                        </span>
                    </p>
                    <p class="text-xs text-muted-foreground mt-0.5">
                        {{ diseaseName(upcomingAppt.diseaseId) }} · {{ upcomingAppt.purpose }}
                    </p>
                    <p v-if="upcomingAppt.hospital" class="text-xs text-muted-foreground">
                        {{ upcomingAppt.hospital }}
                    </p>
                </template>
                <p v-else class="text-sm text-muted-foreground">暂无安排，去添加一条吧 →</p>
            </CardContent>
        </Card>

        <!-- 库存预警 -->
        <Card v-if="lowStockMeds.length" class="cursor-pointer" @click="goTo('medication')">
            <CardContent class="pt-4 pb-4">
                <div class="flex items-center justify-between mb-2">
                    <div class="flex items-center gap-2">
                        <div
                            class="size-9 rounded-lg bg-warning/15 text-warning-foreground flex items-center justify-center"
                        >
                            <Package class="size-5 text-warning" />
                        </div>
                        <p class="text-sm font-semibold">库存预警</p>
                    </div>
                    <Badge variant="warning">{{ lowStockMeds.length }}</Badge>
                </div>
                <ul class="space-y-1.5">
                    <li
                        v-for="m in lowStockMeds"
                        :key="m.id"
                        class="flex items-center justify-between text-sm"
                    >
                        <span class="truncate">{{ m.name }}</span>
                        <span class="text-warning-foreground font-medium">
                            剩 {{ m.stock }} {{ m.dosage }}
                        </span>
                    </li>
                </ul>
            </CardContent>
        </Card>

        <!-- 数据总览入口 -->
        <Card class="cursor-pointer" @click="goTo('indicators')">
            <CardContent class="pt-4 pb-4">
                <div class="flex items-center justify-between">
                    <div class="flex items-center gap-2">
                        <div
                            class="size-9 rounded-lg bg-primary/10 text-primary flex items-center justify-center"
                        >
                            <Activity class="size-5" />
                        </div>
                        <div>
                            <p class="text-sm font-semibold">指标趋势</p>
                            <p class="text-xs text-muted-foreground">查看你的检测数据变化</p>
                        </div>
                    </div>
                    <ChevronRight class="size-5 text-muted-foreground" />
                </div>
            </CardContent>
        </Card>

        <Separator class="my-2" />
        <p class="text-center text-xs text-muted-foreground">坚持就是胜利 🌿</p>
    </div>
</template>
