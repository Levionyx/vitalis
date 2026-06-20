<script setup lang="ts">
import { ref } from 'vue'
import { toast } from 'vue-sonner'
import { Plus, Pencil, Trash2, Pill, Activity, ChevronLeft } from 'lucide-vue-next'

import { Card, CardContent } from '@/components/ui/card'
import { Button } from '@/components/ui/button'
import { Input } from '@/components/ui/input'
import { Textarea } from '@/components/ui/textarea'
import { Label } from '@/components/ui/label'
import { Badge } from '@/components/ui/badge'
import { Tabs, TabsList, TabsTrigger, TabsContent } from '@/components/ui/tabs'
import {
    Dialog,
    DialogContent,
    DialogDescription,
    DialogFooter,
    DialogHeader,
    DialogTitle,
} from '@/components/ui/dialog'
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

import { useAppData } from '@/composables/useAppData'
import { useMedicationCrud } from '@/composables/useMedicationCrud'
import { useIndicatorCrud } from '@/composables/useIndicatorCrud'
import type { HealthIndicator, Medication } from '@/lib/types'

const props = defineProps<{ diseaseId: string | null }>()
const emit = defineEmits<{ (e: 'back'): void }>()

const { appData } = useAppData()
const medCrud = useMedicationCrud()
const indCrud = useIndicatorCrud()

// ============== 药物 ==============
const medDialog = ref(false)
const editingMed = ref<Medication | null>(null)
const medForm = ref({
    name: '',
    dosage: '',
    frequency: '',
    reminderTime: '',
    stock: 30,
    stockWarningLevel: 7,
    isActive: true,
})

function openAddMed() {
    editingMed.value = null
    medForm.value = {
        name: '',
        dosage: '',
        frequency: '每日一次',
        reminderTime: '08:00',
        stock: 30,
        stockWarningLevel: 7,
        isActive: true,
    }
    medDialog.value = true
}

function openEditMed(m: Medication) {
    editingMed.value = m
    medForm.value = {
        name: m.name,
        dosage: m.dosage,
        frequency: m.frequency,
        reminderTime: m.reminderTime ?? '',
        stock: m.stock,
        stockWarningLevel: m.stockWarningLevel,
        isActive: m.isActive,
    }
    medDialog.value = true
}

async function submitMed(e: Event) {
    e.preventDefault()
    if (submitting.value || !props.diseaseId) return
    submitting.value = true
    try {
        if (editingMed.value) {
            await medCrud.update(editingMed.value.id, medForm.value)
            toast.success('已更新药物')
        } else {
            await medCrud.add({ diseaseId: props.diseaseId, ...medForm.value })
            toast.success('已添加药物')
        }
        medDialog.value = false
    } catch (err) {
        console.error('[med.save] error', err)
        toast.error('保存失败:' + ((err as Error)?.message ?? '请重试'))
    } finally {
        submitting.value = false
    }
}

// ============== 指标 ==============
const indDialog = ref(false)
const editingInd = ref<HealthIndicator | null>(null)
const indForm = ref({
    name: '',
    unit: '',
    normalMin: undefined as number | undefined,
    normalMax: undefined as number | undefined,
    description: '',
})

function openAddInd() {
    editingInd.value = null
    indForm.value = {
        name: '',
        unit: '',
        normalMin: undefined,
        normalMax: undefined,
        description: '',
    }
    indDialog.value = true
}

function openEditInd(i: HealthIndicator) {
    editingInd.value = i
    indForm.value = {
        name: i.name,
        unit: i.unit,
        normalMin: i.normalMin,
        normalMax: i.normalMax,
        description: i.description ?? '',
    }
    indDialog.value = true
}

async function submitInd(e: Event) {
    e.preventDefault()
    if (submitting.value || !props.diseaseId) return
    submitting.value = true
    try {
        if (editingInd.value) {
            await indCrud.update(editingInd.value.id, indForm.value)
            toast.success('已更新指标')
        } else {
            await indCrud.add({ diseaseId: props.diseaseId, ...indForm.value })
            toast.success('已添加指标')
        }
        indDialog.value = false
    } catch (err) {
        console.error('[ind.save] error', err)
        toast.error('保存失败:' + ((err as Error)?.message ?? '请重试'))
    } finally {
        submitting.value = false
    }
}

// ============== 删除确认 ==============
const pendingDelete = ref<{ kind: 'med' | 'ind'; id: string; name: string } | null>(null)
const submitting = ref(false)

async function confirmDelete() {
    if (!pendingDelete.value || submitting.value) return
    const { kind, id, name } = pendingDelete.value
    submitting.value = true
    try {
        if (kind === 'med') {
            await medCrud.remove(id)
            toast.success(`已删除药物「${name}」`)
        } else {
            await indCrud.remove(id)
            toast.success(`已删除指标「${name}」`)
        }
        pendingDelete.value = null
    } catch (err) {
        console.error('[delete] error', err)
        toast.error('删除失败:' + ((err as Error)?.message ?? '请重试'))
    } finally {
        submitting.value = false
    }
}

const meds = () => appData.value.medications.filter((m) => m.diseaseId === props.diseaseId)
const inds = () => appData.value.healthIndicators.filter((i) => i.diseaseId === props.diseaseId)
</script>

<template>
    <div class="flex flex-col gap-4">
        <div class="flex items-center gap-2">
            <Button variant="ghost" size="icon" @click="emit('back')">
                <ChevronLeft class="size-5" />
            </Button>
            <h2 class="text-lg font-semibold">
                {{ appData.diseases.find((d) => d.id === diseaseId)?.name ?? '病种详情' }}
            </h2>
        </div>

        <Tabs default-value="meds">
            <TabsList class="w-full grid grid-cols-2">
                <TabsTrigger value="meds">
                    <Pill class="size-4 mr-1" />
                    药物
                </TabsTrigger>
                <TabsTrigger value="inds">
                    <Activity class="size-4 mr-1" />
                    指标
                </TabsTrigger>
            </TabsList>

            <!-- 药物 -->
            <TabsContent value="meds" class="space-y-3">
                <Button class="w-full" @click="openAddMed">
                    <Plus class="size-4" />
                    添加药物
                </Button>
                <div
                    v-if="meds().length === 0"
                    class="text-center text-sm text-muted-foreground py-8"
                >
                    暂无药物
                </div>
                <Card v-for="m in meds()" :key="m.id">
                    <CardContent class="pt-4 pb-4 flex items-start justify-between gap-3">
                        <div class="flex-1 min-w-0">
                            <div class="flex items-center gap-2">
                                <p class="font-medium">{{ m.name }}</p>
                                <Badge v-if="!m.isActive" variant="secondary">已停用</Badge>
                                <Badge v-else variant="success">服用中</Badge>
                            </div>
                            <p class="text-xs text-muted-foreground mt-1">
                                {{ m.dosage }} · {{ m.frequency }}
                                <span v-if="m.reminderTime">· 提醒 {{ m.reminderTime }}</span>
                            </p>
                            <p class="text-xs text-muted-foreground">
                                库存 {{ m.stock }} / 预警 {{ m.stockWarningLevel }}
                            </p>
                        </div>
                        <div class="flex flex-col gap-1">
                            <Button size="icon" variant="ghost" @click="openEditMed(m)">
                                <Pencil class="size-4" />
                            </Button>
                            <Button
                                size="icon"
                                variant="ghost"
                                class="text-destructive"
                                @click="pendingDelete = { kind: 'med', id: m.id, name: m.name }"
                            >
                                <Trash2 class="size-4" />
                            </Button>
                        </div>
                    </CardContent>
                </Card>
            </TabsContent>

            <!-- 指标 -->
            <TabsContent value="inds" class="space-y-3">
                <Button class="w-full" @click="openAddInd">
                    <Plus class="size-4" />
                    添加指标
                </Button>
                <div
                    v-if="inds().length === 0"
                    class="text-center text-sm text-muted-foreground py-8"
                >
                    暂无指标
                </div>
                <Card v-for="i in inds()" :key="i.id">
                    <CardContent class="pt-4 pb-4 flex items-start justify-between gap-3">
                        <div class="flex-1 min-w-0">
                            <p class="font-medium">{{ i.name }}</p>
                            <p class="text-xs text-muted-foreground mt-0.5">
                                单位：{{ i.unit }}
                                <span v-if="i.normalMin !== undefined || i.normalMax !== undefined">
                                    · 正常
                                    <template
                                        v-if="
                                            i.normalMin !== undefined && i.normalMax !== undefined
                                        "
                                    >
                                        {{ i.normalMin }} ~ {{ i.normalMax }}
                                    </template>
                                    <template v-else-if="i.normalMax !== undefined">
                                        ≤ {{ i.normalMax }}
                                    </template>
                                    <template v-else>≥ {{ i.normalMin }}</template>
                                </span>
                            </p>
                            <p v-if="i.description" class="text-xs text-muted-foreground">
                                {{ i.description }}
                            </p>
                        </div>
                        <div class="flex flex-col gap-1">
                            <Button size="icon" variant="ghost" @click="openEditInd(i)">
                                <Pencil class="size-4" />
                            </Button>
                            <Button
                                size="icon"
                                variant="ghost"
                                class="text-destructive"
                                @click="pendingDelete = { kind: 'ind', id: i.id, name: i.name }"
                            >
                                <Trash2 class="size-4" />
                            </Button>
                        </div>
                    </CardContent>
                </Card>
            </TabsContent>
        </Tabs>

        <!-- 药物对话框 -->
        <Dialog v-model:open="medDialog">
            <DialogContent>
                <DialogHeader>
                    <DialogTitle>{{ editingMed ? '编辑药物' : '添加药物' }}</DialogTitle>
                    <DialogDescription>填写药物信息以加入健康管家</DialogDescription>
                </DialogHeader>
                <form class="flex flex-col gap-3" @submit="submitMed">
                    <div class="grid gap-1.5">
                        <Label>名称</Label>
                        <Input v-model="medForm.name" required />
                    </div>
                    <div class="grid grid-cols-2 gap-3">
                        <div class="grid gap-1.5">
                            <Label>剂量</Label>
                            <Input v-model="medForm.dosage" placeholder="如 0.5mg" required />
                        </div>
                        <div class="grid gap-1.5">
                            <Label>频次</Label>
                            <Input v-model="medForm.frequency" placeholder="如 每日一次" required />
                        </div>
                    </div>
                    <div class="grid grid-cols-3 gap-3">
                        <div class="grid gap-1.5">
                            <Label>提醒时间</Label>
                            <Input v-model="medForm.reminderTime" type="time" />
                        </div>
                        <div class="grid gap-1.5">
                            <Label>库存</Label>
                            <Input v-model.number="medForm.stock" type="number" min="0" />
                        </div>
                        <div class="grid gap-1.5">
                            <Label>预警值</Label>
                            <Input
                                v-model.number="medForm.stockWarningLevel"
                                type="number"
                                min="0"
                            />
                        </div>
                    </div>
                    <label class="flex items-center gap-2 text-sm">
                        <input
                            v-model="medForm.isActive"
                            type="checkbox"
                            class="size-4 accent-primary"
                        />
                        正在服用
                    </label>
                    <DialogFooter class="mt-2">
                        <Button type="button" variant="outline" @click="medDialog = false">
                            取消
                        </Button>
                        <Button type="submit">保存</Button>
                    </DialogFooter>
                </form>
            </DialogContent>
        </Dialog>

        <!-- 指标对话框 -->
        <Dialog v-model:open="indDialog">
            <DialogContent>
                <DialogHeader>
                    <DialogTitle>{{ editingInd ? '编辑指标' : '添加指标' }}</DialogTitle>
                    <DialogDescription>为该病种添加一项需要追踪的检测</DialogDescription>
                </DialogHeader>
                <form class="flex flex-col gap-3" @submit="submitInd">
                    <div class="grid grid-cols-2 gap-3">
                        <div class="grid gap-1.5">
                            <Label>名称</Label>
                            <Input v-model="indForm.name" required />
                        </div>
                        <div class="grid gap-1.5">
                            <Label>单位</Label>
                            <Input v-model="indForm.unit" placeholder="如 U/L" required />
                        </div>
                    </div>
                    <div class="grid grid-cols-2 gap-3">
                        <div class="grid gap-1.5">
                            <Label>正常最小</Label>
                            <Input v-model.number="indForm.normalMin" type="number" step="any" />
                        </div>
                        <div class="grid gap-1.5">
                            <Label>正常最大</Label>
                            <Input v-model.number="indForm.normalMax" type="number" step="any" />
                        </div>
                    </div>
                    <div class="grid gap-1.5">
                        <Label>说明</Label>
                        <Textarea v-model="indForm.description" :rows="2" />
                    </div>
                    <DialogFooter class="mt-2">
                        <Button type="button" variant="outline" @click="indDialog = false">
                            取消
                        </Button>
                        <Button type="submit">保存</Button>
                    </DialogFooter>
                </form>
            </DialogContent>
        </Dialog>

        <!-- 删除确认 -->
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
                    <AlertDialogTitle>确认删除？</AlertDialogTitle>
                    <AlertDialogDescription>
                        即将删除「{{
                            pendingDelete?.name
                        }}」，其相关日志/记录将一并清理，此操作不可撤销。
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
