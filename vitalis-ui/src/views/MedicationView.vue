<script setup lang="ts">
import { computed, ref } from 'vue'
import { addDays, format } from 'date-fns'
import { ChevronLeft, ChevronRight, Bell, Pill, AlertTriangle } from 'lucide-vue-next'
import { toast } from 'vue-sonner'

import { Card, CardContent } from '@/components/ui/card'
import { Checkbox } from '@/components/ui/checkbox'
import { Badge } from '@/components/ui/badge'
import { Button } from '@/components/ui/button'

import { useAppData } from '@/composables/useAppData'
import { useMedicationLogCrud } from '@/composables/useMedicationLogCrud'
import { useStreak } from '@/composables/useStreak'
import { fmtDate } from '@/lib/format'
import type { Medication } from '@/lib/types'

const { appData } = useAppData()
const { toggle, isToggling } = useMedicationLogCrud()

const selectedDate = ref(new Date())
const todayKey = format(new Date(), 'yyyy-MM-dd')
const selectedKey = computed(() => format(selectedDate.value, 'yyyy-MM-dd'))

function shift(delta: number) {
    selectedDate.value = addDays(selectedDate.value, delta)
    // 不允许选太远的未来（最多 +7 天）
    if (selectedDate.value > addDays(new Date(), 7)) {
        selectedDate.value = addDays(new Date(), 7)
    }
}

const grouped = computed(() => {
    const map = new Map<string, Medication[]>()
    for (const m of appData.value.medications) {
        if (m == null || !m.isActive) continue
        if (!map.has(m.diseaseId)) map.set(m.diseaseId, [])
        map.get(m.diseaseId)!.push(m)
    }
    return map
})

function isTaken(medId: string, date: string): boolean {
    return appData.value.medicationLogs.some(
        (l) => l != null && l.medicationId === medId && l.date === date && l.taken,
    )
}

async function onToggle(med: Medication) {
    // UI 层防抖:正在 toggle 的药物,checkbox 自动禁用
    if (isToggling(med.id, selectedKey.value)) return

    try {
        await toggle(med.id, selectedKey.value)
        // 打卡成功后,如果该药库存低,提示用户
        const fresh = appData.value.medications.find((m) => m.id === med.id)
        if (selectedKey.value === todayKey && fresh && fresh.stock <= fresh.stockWarningLevel) {
            toast.warning(`${fresh.name} 库存较低,及时补充`, {
                description: `剩余 ${fresh.stock} ${fresh.dosage ?? ''}`,
            })
        }
    } catch (err) {
        console.error('[toggle] error', err)
        toast.error('打卡失败:' + ((err as Error)?.message ?? '请重试'))
    }
}

function diseaseName(id: string) {
    return appData.value.diseases.find((d) => d.id === id)?.name ?? '—'
}

const streak = useStreak(
    () => appData.value.medications,
    () => appData.value.medicationLogs,
)
// 当月依从率
const monthRate = computed(() => streak.monthAdherence())

// 当月日历热力图
const calendar = computed(() => {
    const now = new Date()
    const y = now.getFullYear()
    const m = now.getMonth()
    const daysInMonth = new Date(y, m + 1, 0).getDate()
    const firstWeekday = (new Date(y, m, 1).getDay() + 6) % 7 // 周一为 0
    const cells: { day: number | null; key: string | null; level: number }[] = []
    for (let i = 0; i < firstWeekday; i++) cells.push({ day: null, key: null, level: 0 })
    // 计算每日完成度
    const activeIds = new Set(appData.value.medications.filter((m) => m.isActive).map((m) => m.id))
    const required = activeIds.size
    for (let d = 1; d <= daysInMonth; d++) {
        const key = format(new Date(y, m, d), 'yyyy-MM-dd')
        const logsToday = appData.value.medicationLogs.filter(
            (l) => l.date === key && l.taken && activeIds.has(l.medicationId),
        )
        const taken = logsToday.length
        let level = 0
        if (required > 0) {
            const ratio = taken / required
            if (ratio >= 1) level = 4
            else if (ratio >= 0.75) level = 3
            else if (ratio >= 0.5) level = 2
            else if (ratio > 0) level = 1
        }
        cells.push({ day: d, key, level })
    }
    return { cells, required }
})

const levelBg = ['', 'bg-primary/15', 'bg-primary/30', 'bg-primary/55', 'bg-primary']
</script>

<template>
    <div class="flex flex-col gap-4 px-4 pt-6 pb-4">
        <!-- 日期切换器 -->
        <Card>
            <CardContent class="pt-4 pb-3 flex items-center justify-between">
                <Button size="icon" variant="ghost" @click="shift(-1)">
                    <ChevronLeft class="size-5" />
                </Button>
                <div class="text-center">
                    <p class="text-base font-semibold">
                        {{ fmtDate(selectedDate) }}
                    </p>
                    <p class="text-xs text-muted-foreground">
                        {{ selectedKey === todayKey ? '今天' : '其他日期' }}
                    </p>
                </div>
                <Button size="icon" variant="ghost" @click="shift(1)">
                    <ChevronRight class="size-5" />
                </Button>
            </CardContent>
        </Card>

        <!-- 当日打卡列表 -->
        <div v-if="grouped.size === 0" class="text-center text-sm text-muted-foreground py-12">
            <Pill class="size-8 mx-auto mb-2 opacity-50" />
            <p>还没有正在服用的药物</p>
            <p class="text-xs mt-1">去「我的」→ 设置中添加</p>
        </div>

        <template v-else>
            <template v-for="[diseaseId, meds] in grouped" :key="diseaseId">
                <p v-if="grouped.size > 1" class="text-xs text-muted-foreground text-center">
                    —— {{ diseaseName(diseaseId) }} ——
                </p>
                <Card
                    v-for="m in meds"
                    :key="m.id"
                    :class="isTaken(m.id, selectedKey) ? 'border-primary/40' : undefined"
                >
                    <CardContent class="pt-4 pb-4 flex items-center gap-3">
                        <Checkbox
                            :model-value="isTaken(m.id, selectedKey)"
                            :disabled="selectedKey > todayKey || isToggling(m.id, selectedKey)"
                            @update:model-value="onToggle(m)"
                        />
                        <div class="flex-1 min-w-0">
                            <div class="flex items-center gap-2">
                                <p class="font-medium truncate">{{ m.name }}</p>
                                <Badge v-if="m.stock <= m.stockWarningLevel" variant="warning">
                                    <AlertTriangle class="size-3" />
                                    库存 {{ m.stock }}
                                </Badge>
                            </div>
                            <p class="text-xs text-muted-foreground mt-0.5">
                                {{ m.dosage }} · {{ m.frequency }}
                                <span
                                    v-if="m.reminderTime"
                                    class="inline-flex items-center gap-0.5"
                                >
                                    ·
                                    <Bell class="size-3" />
                                    {{ m.reminderTime }}
                                </span>
                            </p>
                        </div>
                    </CardContent>
                </Card>
            </template>
        </template>

        <!-- 当月依从率 + 日历热力图 -->
        <Card>
            <CardContent class="pt-4 pb-4">
                <div class="flex items-center justify-between mb-3">
                    <div>
                        <p class="text-sm font-semibold">本月依从率</p>
                        <p class="text-xs text-muted-foreground">按活跃药物计算</p>
                    </div>
                    <p class="text-2xl font-bold text-primary">{{ monthRate }}%</p>
                </div>
                <div class="grid grid-cols-7 gap-1">
                    <div
                        v-for="(c, i) in calendar.cells"
                        :key="i"
                        class="aspect-square rounded-sm text-[10px] flex items-center justify-center"
                        :class="c.day ? levelBg[c.level] : ''"
                    >
                        <span
                            v-if="c.day"
                            :class="c.level >= 3 ? 'text-primary-foreground' : 'text-foreground/70'"
                        >
                            {{ c.day }}
                        </span>
                    </div>
                </div>
                <div
                    class="mt-3 flex items-center justify-end gap-1 text-[10px] text-muted-foreground"
                >
                    <span>少</span>
                    <span
                        v-for="(b, i) in levelBg.slice(1)"
                        :key="i"
                        class="inline-block size-3 rounded-sm"
                        :class="b"
                    />
                    <span>多</span>
                </div>
            </CardContent>
        </Card>
    </div>
</template>
