<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { format } from 'date-fns'
import {
    Plus,
    TrendingUp,
    TrendingDown,
    Minus,
    Activity,
    ArrowDown,
    Trash2,
} from 'lucide-vue-next'
import { toast } from 'vue-sonner'

import { Card, CardContent } from '@/components/ui/card'
import { Button } from '@/components/ui/button'
import { Badge } from '@/components/ui/badge'

import { useAppData } from '@/composables/useAppData'
import { useRecordCrud } from '@/composables/useRecordCrud'
import IndicatorChart from '@/components/IndicatorChart.vue'
import AddRecordDialog from '@/components/AddRecordDialog.vue'
import {
    AlertDialog,
    AlertDialogAction,
    AlertDialogCancel,
    AlertDialogContent,
    AlertDialogDescription,
    AlertDialogFooter,
    AlertDialogHeader,
    AlertDialogTitle,
} from '@/components/ui/alert-dialog'

const { appData } = useAppData()
const recordCrud = useRecordCrud()

const selectedDiseaseId = ref<string | null>(null)
const selectedIndicatorId = ref<string | null>(null)
const dialogOpen = ref(false)
const pendingDelete = ref<{ id: string; label: string } | null>(null)

onMounted(() => {
    // 单病种时自动选择
    if (appData.value.diseases.length === 1) {
        selectedDiseaseId.value = appData.value.diseases[0]!.id
    }
})

const diseaseIndicators = computed(() =>
    appData.value.healthIndicators.filter((i) => i.diseaseId === selectedDiseaseId.value),
)

const currentIndicator = computed(
    () => diseaseIndicators.value.find((i) => i.id === selectedIndicatorId.value) ?? null,
)

const currentRecords = computed(() =>
    appData.value.healthRecords
        .filter((r) => r.indicatorId === selectedIndicatorId.value)
        .sort((a, b) => a.date.localeCompare(b.date)),
)

const latestRecord = computed(() => {
    const list = currentRecords.value
    return list.length > 0 ? list[list.length - 1]! : null
})

const previousRecord = computed(() => {
    const list = currentRecords.value
    return list.length > 1 ? list[list.length - 2]! : null
})

const trend = computed(() => {
    if (!latestRecord.value || !previousRecord.value) return 0
    return latestRecord.value.value - previousRecord.value.value
})

const status = computed(() => {
    if (!latestRecord.value || !currentIndicator.value) return 'unknown'
    const v = latestRecord.value.value
    const { normalMin, normalMax } = currentIndicator.value
    if (normalMin !== undefined && v < normalMin) return 'low'
    if (normalMax !== undefined && v > normalMax) return 'high'
    return 'normal'
})

function enterDisease(id: string) {
    selectedDiseaseId.value = id
    selectedIndicatorId.value = null
}

function selectIndicator(id: string) {
    selectedIndicatorId.value = id
}

function openAdd() {
    if (!selectedIndicatorId.value && diseaseIndicators.value.length > 0) {
        selectedIndicatorId.value = diseaseIndicators.value[0]!.id
    }
    dialogOpen.value = true
}

function confirmDelete() {
    if (!pendingDelete.value) return
    recordCrud.remove(pendingDelete.value.id)
    toast.success('已删除记录')
    pendingDelete.value = null
}
</script>

<template>
    <div class="flex flex-col gap-4 px-4 pt-6 pb-4">
        <!-- 病种选择入口（多病种时显示） -->
        <template v-if="!selectedDiseaseId">
            <header>
                <h1 class="text-lg font-semibold">检测指标</h1>
                <p class="text-xs text-muted-foreground">选择一个病种查看指标</p>
            </header>
            <div
                v-if="appData.diseases.length === 0"
                class="text-center text-sm text-muted-foreground py-12"
            >
                <Activity class="size-8 mx-auto mb-2 opacity-50" />
                <p>还没有病种</p>
            </div>
            <Card
                v-for="d in appData.diseases"
                :key="d.id"
                class="cursor-pointer hover:bg-accent/40 transition"
                @click="enterDisease(d.id)"
            >
                <CardContent class="pt-4 pb-4 flex items-center justify-between">
                    <div>
                        <p class="font-medium">{{ d.name }}</p>
                        <p class="text-xs text-muted-foreground">
                            {{
                                appData.healthIndicators.filter((i) => i.diseaseId === d.id).length
                            }}
                            项指标 ·
                            {{
                                appData.healthRecords.filter((r) => {
                                    const ind = appData.healthIndicators.find(
                                        (i) => i.id === r.indicatorId,
                                    )
                                    return ind?.diseaseId === d.id
                                }).length
                            }}
                            条记录
                        </p>
                    </div>
                    <Badge variant="secondary">查看</Badge>
                </CardContent>
            </Card>
        </template>

        <!-- 指标详情 -->
        <template v-else>
            <div class="flex items-center gap-2">
                <Button variant="ghost" size="icon" @click="selectedDiseaseId = null">
                    <ArrowDown class="size-5 -rotate-90" />
                </Button>
                <h1 class="text-lg font-semibold">
                    {{ appData.diseases.find((d) => d.id === selectedDiseaseId)?.name }}
                </h1>
            </div>

            <div
                v-if="diseaseIndicators.length === 0"
                class="text-center text-sm text-muted-foreground py-8"
            >
                还没有指标，请到「我的」→ 设置中添加
            </div>

            <template v-else>
                <!-- 指标切换 -->
                <div class="flex gap-2 overflow-x-auto no-scrollbar -mx-1 px-1">
                    <Button
                        v-for="ind in diseaseIndicators"
                        :key="ind.id"
                        size="sm"
                        :variant="selectedIndicatorId === ind.id ? 'default' : 'outline'"
                        class="rounded-full shrink-0"
                        @click="selectIndicator(ind.id)"
                    >
                        {{ ind.name }}
                    </Button>
                </div>

                <Card v-if="currentIndicator">
                    <CardContent class="pt-4 pb-4">
                        <div class="flex items-start justify-between gap-3">
                            <div>
                                <p class="text-xs text-muted-foreground">
                                    {{ currentIndicator.name }} · {{ currentIndicator.unit }}
                                </p>
                                <p v-if="latestRecord" class="text-3xl font-bold mt-1">
                                    {{ latestRecord.value }}
                                    <span class="text-base font-normal text-muted-foreground">
                                        {{ currentIndicator.unit }}
                                    </span>
                                </p>
                                <p v-else class="text-sm text-muted-foreground mt-2">暂无数据</p>
                            </div>
                            <div class="text-right">
                                <Badge v-if="status === 'normal'" variant="success">正常</Badge>
                                <Badge v-else-if="status === 'high'" variant="destructive">
                                    偏高
                                </Badge>
                                <Badge v-else-if="status === 'low'" variant="warning">偏低</Badge>
                                <p v-if="latestRecord" class="text-xs text-muted-foreground mt-1">
                                    {{ format(new Date(latestRecord.date), 'yyyy-MM-dd') }}
                                </p>
                            </div>
                        </div>

                        <p
                            v-if="latestRecord && previousRecord"
                            class="text-xs flex items-center gap-1 mt-2"
                            :class="
                                trend > 0
                                    ? 'text-destructive'
                                    : trend < 0
                                      ? 'text-success'
                                      : 'text-muted-foreground'
                            "
                        >
                            <TrendingUp v-if="trend > 0" class="size-3" />
                            <TrendingDown v-else-if="trend < 0" class="size-3" />
                            <Minus v-else class="size-3" />
                            较上次 {{ trend > 0 ? '+' : '' }}{{ trend }} {{ currentIndicator.unit }}
                        </p>
                    </CardContent>
                </Card>

                <!-- 折线图 -->
                <Card v-if="currentIndicator && currentRecords.length > 0">
                    <CardContent class="pt-4 pb-4">
                        <IndicatorChart :indicator="currentIndicator" :records="currentRecords" />
                    </CardContent>
                </Card>

                <Button class="w-full" @click="openAdd">
                    <Plus class="size-4" />
                    添加记录
                </Button>

                <!-- 历史记录 -->
                <Card v-if="currentRecords.length > 0">
                    <CardContent class="pt-2 pb-2">
                        <p class="text-sm font-semibold px-2 pt-2 pb-1">历史记录</p>
                        <ul class="divide-y">
                            <li
                                v-for="r in [...currentRecords].reverse()"
                                :key="r.id"
                                class="flex items-center justify-between py-2.5 px-2 text-sm"
                            >
                                <div>
                                    <p class="font-medium">
                                        {{ r.value }}
                                        <span class="text-xs text-muted-foreground">
                                            {{ currentIndicator?.unit }}
                                        </span>
                                    </p>
                                    <p class="text-xs text-muted-foreground">
                                        {{ r.date }}
                                        <span v-if="r.note">· {{ r.note }}</span>
                                    </p>
                                </div>
                                <Button
                                    size="icon"
                                    variant="ghost"
                                    class="text-destructive"
                                    @click="
                                        pendingDelete = { id: r.id, label: `${r.date} ${r.value}` }
                                    "
                                >
                                    <Trash2 class="size-4" />
                                </Button>
                            </li>
                        </ul>
                    </CardContent>
                </Card>
            </template>
        </template>

        <AddRecordDialog
            v-model:open="dialogOpen"
            :default-indicator-id="selectedIndicatorId ?? undefined"
        />

        <AlertDialog
            :open="!!pendingDelete"
            @update:open="
                (v: boolean) => {
                    if (!v) pendingDelete = null
                }
            "
        >
            <AlertDialogContent>
                <AlertDialogHeader>
                    <AlertDialogTitle>删除记录？</AlertDialogTitle>
                    <AlertDialogDescription>
                        即将删除「{{ pendingDelete?.label }}」，此操作不可撤销。
                    </AlertDialogDescription>
                </AlertDialogHeader>
                <AlertDialogFooter>
                    <AlertDialogCancel>取消</AlertDialogCancel>
                    <AlertDialogAction @click="confirmDelete">确认删除</AlertDialogAction>
                </AlertDialogFooter>
            </AlertDialogContent>
        </AlertDialog>
    </div>
</template>
