<script setup lang="ts">
import { ref, watch } from 'vue'
import { format } from 'date-fns'
import { toast } from 'vue-sonner'

import {
    Dialog,
    DialogContent,
    DialogDescription,
    DialogFooter,
    DialogHeader,
    DialogTitle,
} from '@/components/ui/dialog'
import { Button } from '@/components/ui/button'
import { Input } from '@/components/ui/input'
import { Textarea } from '@/components/ui/textarea'
import { Label } from '@/components/ui/label'

import { useRecordCrud } from '@/composables/useRecordCrud'
import { useAppData } from '@/composables/useAppData'

interface Props {
    open: boolean
    defaultIndicatorId?: string
    defaultDate?: string
}

const props = defineProps<Props>()
const emit = defineEmits<{
    (e: 'update:open', v: boolean): void
}>()

const { appData } = useAppData()
const recordCrud = useRecordCrud()

const indicatorId = ref('')
const date = ref(format(new Date(), 'yyyy-MM-dd'))
const value = ref('')
const note = ref('')

watch(
    () => props.open,
    (v) => {
        if (v) {
            indicatorId.value =
                props.defaultIndicatorId ?? appData.value.healthIndicators[0]?.id ?? ''
            date.value = props.defaultDate ?? format(new Date(), 'yyyy-MM-dd')
            value.value = ''
            note.value = ''
        }
    },
)

function onSubmit(e: Event) {
    e.preventDefault()
    if (!indicatorId.value) {
        toast.error('请选择指标')
        return
    }
    const num = Number(value.value)
    if (Number.isNaN(num)) {
        toast.error('请输入有效数值')
        return
    }
    recordCrud.add({
        indicatorId: indicatorId.value,
        date: date.value,
        value: num,
        note: note.value || undefined,
    })
    toast.success('已添加检测记录')
    emit('update:open', false)
}
</script>

<template>
    <Dialog :open="open" @update:open="emit('update:open', $event)">
        <DialogContent>
            <DialogHeader>
                <DialogTitle>添加检测记录</DialogTitle>
                <DialogDescription>记录一次检测数值，便于追踪趋势</DialogDescription>
            </DialogHeader>

            <form class="flex flex-col gap-3" @submit="onSubmit">
                <div class="grid gap-1.5">
                    <Label>指标</Label>
                    <select
                        v-model="indicatorId"
                        class="h-10 rounded-md border border-input bg-background px-3 text-sm shadow-sm focus:outline-none focus:ring-2 focus:ring-ring"
                        required
                    >
                        <option
                            v-for="ind in appData.healthIndicators"
                            :key="ind.id"
                            :value="ind.id"
                        >
                            {{ ind.name }}（{{ ind.unit }}）
                        </option>
                    </select>
                </div>

                <div class="grid grid-cols-2 gap-3">
                    <div class="grid gap-1.5">
                        <Label>日期</Label>
                        <Input v-model="date" type="date" required />
                    </div>
                    <div class="grid gap-1.5">
                        <Label>数值</Label>
                        <Input
                            v-model="value"
                            type="number"
                            step="any"
                            placeholder="如 35"
                            required
                        />
                    </div>
                </div>

                <div class="grid gap-1.5">
                    <Label>备注（可选）</Label>
                    <Textarea v-model="note" placeholder="例：复查结果" :rows="2" />
                </div>

                <DialogFooter class="mt-2">
                    <Button type="button" variant="outline" @click="emit('update:open', false)">
                        取消
                    </Button>
                    <Button type="submit">保存</Button>
                </DialogFooter>
            </form>
        </DialogContent>
    </Dialog>
</template>
