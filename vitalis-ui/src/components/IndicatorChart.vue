<script setup lang="ts">
import { computed } from 'vue'
import { VisXYContainer, VisLine, VisArea, VisCrosshair, VisTooltip, VisAxis } from '@unovis/vue'
import type { HealthRecord, HealthIndicator } from '@/lib/types'

interface Props {
    indicator: HealthIndicator
    records: HealthRecord[]
}

const props = defineProps<Props>()

const sorted = computed(() => {
    return [...props.records].sort((a, b) => a.date.localeCompare(b.date))
})

const data = computed(() =>
    sorted.value.map((r) => ({
        date: r.date,
        value: r.value,
    })),
)

const x = (_: unknown, i: number) => i
const y = (d: { value: number }) => d.value

const yLabel = computed(() => `${props.indicator.name} (${props.indicator.unit})`)

const hasNormalRange = computed(
    () => props.indicator.normalMin !== undefined || props.indicator.normalMax !== undefined,
)

// Crosshair 模板：在 setup 顶层定义避免模板字符串被 Vue 解析
const crosshairTemplate = (d: { date: string; value: number }): string =>
    [
        '<div class="rounded-md border bg-background px-2 py-1 text-xs shadow-sm">',
        `  <div class="text-muted-foreground">${d.date}</div>`,
        `  <div class="font-semibold">${d.value} ${props.indicator.unit}</div>`,
        '</div>',
    ].join('\n')
</script>

<template>
    <div class="w-full">
        <VisXYContainer
            :data="data"
            :height="240"
            :padding="{ top: 16, right: 8, bottom: 32, left: 48 }"
        >
            <VisLine :x="x" :y="y" color="var(--primary)" :line-width="2" />
            <VisArea :x="x" :y="y" color="var(--primary)" :opacity="0.12" />
            <VisCrosshair :template="crosshairTemplate" />
            <VisTooltip />
            <VisAxis
                label="日期"
                label-margin-bottom="4"
                position="bottom"
                :tick-format="(v: number) => data[v]?.date.slice(5) ?? ''"
            />
            <VisAxis :label="yLabel" label-margin-left="-32" position="left" />
        </VisXYContainer>

        <div
            v-if="hasNormalRange"
            class="text-xs text-muted-foreground flex items-center gap-2 mt-1"
        >
            <span>正常参考：</span>
            <span v-if="indicator.normalMin !== undefined && indicator.normalMax !== undefined">
                {{ indicator.normalMin }} ~ {{ indicator.normalMax }} {{ indicator.unit }}
            </span>
            <span v-else-if="indicator.normalMax !== undefined">
                ≤ {{ indicator.normalMax }} {{ indicator.unit }}
            </span>
            <span v-else-if="indicator.normalMin !== undefined">
                ≥ {{ indicator.normalMin }} {{ indicator.unit }}
            </span>
        </div>
    </div>
</template>
