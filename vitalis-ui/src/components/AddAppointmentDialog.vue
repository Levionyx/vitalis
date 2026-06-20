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

import { useAppointmentCrud } from '@/composables/useAppointmentCrud'
import { useAppData } from '@/composables/useAppData'
import type { Appointment } from '@/lib/types'

interface Props {
    open: boolean
    edit?: Appointment
}

const props = defineProps<Props>()
const emit = defineEmits<{
    (e: 'update:open', v: boolean): void
}>()

const { appData } = useAppData()
const apt = useAppointmentCrud()

const diseaseId = ref('')
const date = ref(format(new Date(), 'yyyy-MM-dd'))
const time = ref('')
const hospital = ref('')
const doctor = ref('')
const purpose = ref('')
const note = ref('')

watch(
    () => props.open,
    (v) => {
        if (!v) return
        if (props.edit) {
            diseaseId.value = props.edit.diseaseId
            date.value = props.edit.date
            time.value = props.edit.time ?? ''
            hospital.value = props.edit.hospital ?? ''
            doctor.value = props.edit.doctor ?? ''
            purpose.value = props.edit.purpose
            note.value = props.edit.note ?? ''
        } else {
            diseaseId.value = appData.value.diseases[0]?.id ?? ''
            date.value = format(new Date(), 'yyyy-MM-dd')
            time.value = ''
            hospital.value = ''
            doctor.value = ''
            purpose.value = ''
            note.value = ''
        }
    },
)

function onSubmit(e: Event) {
    e.preventDefault()
    if (!diseaseId.value) return toast.error('请选择病种')
    if (!purpose.value.trim()) return toast.error('请输入复诊目的')

    if (props.edit) {
        apt.update(props.edit.id, {
            diseaseId: diseaseId.value,
            date: date.value,
            time: time.value || undefined,
            hospital: hospital.value || undefined,
            doctor: doctor.value || undefined,
            purpose: purpose.value,
            note: note.value || undefined,
        })
        toast.success('已更新复诊')
    } else {
        apt.add({
            diseaseId: diseaseId.value,
            date: date.value,
            time: time.value || undefined,
            hospital: hospital.value || undefined,
            doctor: doctor.value || undefined,
            purpose: purpose.value,
            note: note.value || undefined,
        })
        toast.success('已添加复诊')
    }
    emit('update:open', false)
}
</script>

<template>
    <Dialog :open="open" @update:open="emit('update:open', $event)">
        <DialogContent>
            <DialogHeader>
                <DialogTitle>{{ edit ? '编辑复诊' : '添加复诊' }}</DialogTitle>
                <DialogDescription>
                    {{ edit ? '修改该条复诊信息' : '记录一次复诊安排，方便提醒' }}
                </DialogDescription>
            </DialogHeader>

            <form class="flex flex-col gap-3" @submit="onSubmit">
                <div class="grid gap-1.5">
                    <Label>病种</Label>
                    <select
                        v-model="diseaseId"
                        class="h-10 rounded-md border border-input bg-background px-3 text-sm shadow-sm focus:outline-none focus:ring-2 focus:ring-ring"
                        required
                    >
                        <option v-for="d in appData.diseases" :key="d.id" :value="d.id">
                            {{ d.name }}
                        </option>
                    </select>
                </div>

                <div class="grid grid-cols-2 gap-3">
                    <div class="grid gap-1.5">
                        <Label>日期</Label>
                        <Input v-model="date" type="date" required />
                    </div>
                    <div class="grid gap-1.5">
                        <Label>时间</Label>
                        <Input v-model="time" type="time" />
                    </div>
                </div>

                <div class="grid grid-cols-2 gap-3">
                    <div class="grid gap-1.5">
                        <Label>医院</Label>
                        <Input v-model="hospital" placeholder="如：协和医院" />
                    </div>
                    <div class="grid gap-1.5">
                        <Label>医生</Label>
                        <Input v-model="doctor" placeholder="如：张医生" />
                    </div>
                </div>

                <div class="grid gap-1.5">
                    <Label>复诊目的</Label>
                    <Input v-model="purpose" placeholder="如：肝功能复查" required />
                </div>

                <div class="grid gap-1.5">
                    <Label>备注</Label>
                    <Textarea v-model="note" placeholder="其他注意事项" :rows="2" />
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
