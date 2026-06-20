<script setup lang="ts">
import { computed, ref } from 'vue'
import { differenceInCalendarDays } from 'date-fns'
import { Plus, Pencil, Trash2, CalendarCheck, CalendarClock, CheckCircle2 } from 'lucide-vue-next'
import { toast } from 'vue-sonner'

import { Card, CardContent } from '@/components/ui/card'
import { Button } from '@/components/ui/button'
import { Badge } from '@/components/ui/badge'
import { Tabs, TabsList, TabsTrigger } from '@/components/ui/tabs'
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

import AddAppointmentDialog from '@/components/AddAppointmentDialog.vue'
import { useAppData } from '@/composables/useAppData'
import { useAppointmentCrud } from '@/composables/useAppointmentCrud'
import { fmtDate } from '@/lib/format'
import type { Appointment } from '@/lib/types'

const { appData } = useAppData()
const aptCrud = useAppointmentCrud()

const dialogOpen = ref(false)
const editing = ref<Appointment | null>(null)
const tab = ref<'upcoming' | 'done'>('upcoming')

const pendingDelete = ref<Appointment | null>(null)

const filtered = computed(() => {
    return [...appData.value.appointments]
        .filter((a) => (tab.value === 'upcoming' ? !a.completed : a.completed))
        .sort((a, b) =>
            tab.value === 'upcoming' ? a.date.localeCompare(b.date) : b.date.localeCompare(a.date),
        )
})

function isUpcomingSoon(a: Appointment): boolean {
    if (a.completed) return false
    const diff = differenceInCalendarDays(parseISO(a.date), new Date())
    return diff >= 0 && diff <= 7
}

function parseISO(s: string) {
    const [y, m, d] = s.split('-').map(Number)
    return new Date(y!, (m ?? 1) - 1, d ?? 1)
}

function diseaseName(id: string): string {
    return appData.value.diseases.find((d) => d.id === id)?.name ?? '—'
}

function openAdd() {
    editing.value = null
    dialogOpen.value = true
}

function openEdit(a: Appointment) {
    editing.value = a
    dialogOpen.value = true
}

function markDone(a: Appointment) {
    aptCrud.update(a.id, { completed: true })
    toast.success('已标记为完成')
}

function confirmDelete() {
    if (!pendingDelete.value) return
    aptCrud.remove(pendingDelete.value.id)
    toast.success('已删除复诊')
    pendingDelete.value = null
}
</script>

<template>
    <div class="flex flex-col gap-4 px-4 pt-6 pb-4">
        <header class="flex items-center justify-between">
            <div>
                <h1 class="text-lg font-semibold">复诊日程</h1>
                <p class="text-xs text-muted-foreground">管理你的就诊安排</p>
            </div>
            <Button size="sm" @click="openAdd">
                <Plus class="size-4" />
                新增
            </Button>
        </header>

        <Tabs v-model="tab as any">
            <TabsList class="w-full grid grid-cols-2">
                <TabsTrigger value="upcoming">
                    <CalendarClock class="size-4 mr-1" />
                    待复诊
                </TabsTrigger>
                <TabsTrigger value="done">
                    <CalendarCheck class="size-4 mr-1" />
                    已完成
                </TabsTrigger>
            </TabsList>
        </Tabs>

        <div v-if="filtered.length === 0" class="text-center text-sm text-muted-foreground py-12">
            <CalendarClock class="size-8 mx-auto mb-2 opacity-50" />
            <p>{{ tab === 'upcoming' ? '暂无待复诊' : '暂无已完成' }}</p>
        </div>

        <Card v-for="a in filtered" :key="a.id">
            <CardContent class="pt-4 pb-4">
                <div class="flex items-start justify-between gap-3">
                    <div class="flex-1 min-w-0">
                        <div class="flex items-center gap-2">
                            <p class="font-semibold text-base">{{ a.purpose }}</p>
                            <Badge v-if="isUpcomingSoon(a)" variant="default">即将</Badge>
                            <Badge v-else-if="a.completed" variant="success">已完成</Badge>
                        </div>
                        <p class="text-xs text-muted-foreground mt-0.5">
                            {{ diseaseName(a.diseaseId) }} · {{ fmtDate(a.date) }}
                            <span v-if="a.time">· {{ a.time }}</span>
                        </p>
                        <p v-if="a.hospital" class="text-xs text-muted-foreground">
                            {{ a.hospital }}
                            <span v-if="a.doctor">· {{ a.doctor }}</span>
                        </p>
                        <p v-if="a.note" class="text-xs text-muted-foreground mt-1">{{ a.note }}</p>
                    </div>
                    <div class="flex flex-col gap-1">
                        <Button
                            v-if="!a.completed"
                            size="icon"
                            variant="ghost"
                            @click="markDone(a)"
                        >
                            <CheckCircle2 class="size-4 text-success" />
                        </Button>
                        <Button size="icon" variant="ghost" @click="openEdit(a)">
                            <Pencil class="size-4" />
                        </Button>
                        <Button
                            size="icon"
                            variant="ghost"
                            class="text-destructive"
                            @click="pendingDelete = a"
                        >
                            <Trash2 class="size-4" />
                        </Button>
                    </div>
                </div>
            </CardContent>
        </Card>

        <AddAppointmentDialog v-model:open="dialogOpen" :edit="editing ?? undefined" />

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
                    <AlertDialogTitle>删除复诊？</AlertDialogTitle>
                    <AlertDialogDescription>
                        即将删除「{{ pendingDelete?.purpose }}」，此操作不可撤销。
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
