<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { ChevronLeft, Plus, Pencil, Trash2, ChevronRight } from 'lucide-vue-next'
import { toast } from 'vue-sonner'

import { Card, CardContent } from '@/components/ui/card'
import { Button } from '@/components/ui/button'
import { Badge } from '@/components/ui/badge'
import { Input } from '@/components/ui/input'
import { Textarea } from '@/components/ui/textarea'
import { Label } from '@/components/ui/label'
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

import BackupView from '@/views/BackupView.vue'
import DiseaseDetailView from '@/views/DiseaseDetailView.vue'
import { useAppData } from '@/composables/useAppData'
import { useDiseaseCrud } from '@/composables/useDiseaseCrud'

const router = useRouter()
const { appData } = useAppData()
const diseaseCrud = useDiseaseCrud()

const selectedDiseaseId = ref<string | null>(null)
const diseaseDialog = ref(false)
const editing = ref<{ id?: string; name: string; description: string }>({
    name: '',
    description: '',
})
const pendingDelete = ref<{ id: string; name: string } | null>(null)
const submitting = ref(false)

function openAdd() {
    editing.value = { name: '', description: '' }
    diseaseDialog.value = true
}

function openEdit(id: string) {
    const d = appData.value.diseases.find((x) => x.id === id)
    if (!d) return
    editing.value = { id, name: d.name, description: d.description ?? '' }
    diseaseDialog.value = true
}

async function submitDisease(e: Event) {
    e.preventDefault()
    if (submitting.value) return
    if (!editing.value.name.trim()) {
        toast.error('请输入病种名称')
        return
    }
    submitting.value = true
    try {
        if (editing.value.id) {
            await diseaseCrud.update(editing.value.id, {
                name: editing.value.name,
                description: editing.value.description,
            })
            toast.success('已更新')
        } else {
            await diseaseCrud.add({
                name: editing.value.name,
                description: editing.value.description,
            })
            toast.success('已添加')
        }
        diseaseDialog.value = false
    } catch (err) {
        console.error('[disease.save] error', err)
        toast.error('保存失败:' + ((err as Error)?.message ?? '请重试'))
    } finally {
        submitting.value = false
    }
}

async function confirmDelete() {
    if (!pendingDelete.value || submitting.value) return
    const { id } = pendingDelete.value
    submitting.value = true
    try {
        await diseaseCrud.remove(id)
        toast.success('已删除病种')
        pendingDelete.value = null
    } catch (err) {
        console.error('[disease.delete] error', err)
        toast.error('删除失败:' + ((err as Error)?.message ?? '请重试'))
    } finally {
        submitting.value = false
    }
}

function medCount(id: string) {
    return appData.value.medications.filter((m) => m.diseaseId === id).length
}

function indCount(id: string) {
    return appData.value.healthIndicators.filter((i) => i.diseaseId === id).length
}
</script>

<template>
    <div class="flex flex-col gap-4 px-4 pt-6 pb-4">
        <header class="flex items-center gap-2">
            <Button variant="ghost" size="icon" @click="router.push({ name: 'profile' })">
                <ChevronLeft class="size-5" />
            </Button>
            <div>
                <h1 class="text-lg font-semibold">数据管理</h1>
                <p class="text-xs text-muted-foreground">管理病种、药物、指标与备份</p>
            </div>
        </header>

        <!-- 选中病种 → 详情；否则 → 列表 -->
        <DiseaseDetailView
            v-if="selectedDiseaseId"
            :disease-id="selectedDiseaseId"
            @back="selectedDiseaseId = null"
        />

        <template v-else>
            <div class="flex items-center justify-between">
                <p class="text-sm font-semibold">病种列表</p>
                <Button size="sm" @click="openAdd">
                    <Plus class="size-4" />
                    添加病种
                </Button>
            </div>

            <div
                v-if="appData.diseases.length === 0"
                class="text-center text-sm text-muted-foreground py-8"
            >
                还没有病种，添加一个开始吧
            </div>

            <Card
                v-for="d in appData.diseases"
                :key="d.id"
                class="cursor-pointer"
                @click="selectedDiseaseId = d.id"
            >
                <CardContent class="pt-4 pb-4 flex items-center justify-between gap-3">
                    <div class="flex-1 min-w-0">
                        <p class="font-medium">{{ d.name }}</p>
                        <p v-if="d.description" class="text-xs text-muted-foreground line-clamp-1">
                            {{ d.description }}
                        </p>
                        <div class="flex items-center gap-1.5 mt-1.5">
                            <Badge variant="secondary">{{ medCount(d.id) }} 药</Badge>
                            <Badge variant="secondary">{{ indCount(d.id) }} 指标</Badge>
                        </div>
                    </div>
                    <div class="flex gap-1">
                        <Button size="icon" variant="ghost" @click.stop="openEdit(d.id)">
                            <Pencil class="size-4" />
                        </Button>
                        <Button
                            size="icon"
                            variant="ghost"
                            class="text-destructive"
                            @click.stop="pendingDelete = { id: d.id, name: d.name }"
                        >
                            <Trash2 class="size-4" />
                        </Button>
                        <ChevronRight class="size-4 self-center text-muted-foreground" />
                    </div>
                </CardContent>
            </Card>

            <!-- 数据导入导出 -->
            <BackupView />
        </template>

        <!-- 病种对话框 -->
        <Dialog v-model:open="diseaseDialog">
            <DialogContent>
                <DialogHeader>
                    <DialogTitle>{{ editing.id ? '编辑病种' : '添加病种' }}</DialogTitle>
                    <DialogDescription>填写病种名称与描述</DialogDescription>
                </DialogHeader>
                <form class="flex flex-col gap-3" @submit="submitDisease">
                    <div class="grid gap-1.5">
                        <Label>名称</Label>
                        <Input v-model="editing.name" placeholder="如：乙型肝炎" required />
                    </div>
                    <div class="grid gap-1.5">
                        <Label>描述（可选）</Label>
                        <Textarea v-model="editing.description" :rows="2" />
                    </div>
                    <DialogFooter class="mt-2">
                        <Button type="button" variant="outline" @click="diseaseDialog = false">
                            取消
                        </Button>
                        <Button type="submit" :disabled="submitting">
                            {{ submitting ? '保存中…' : '保存' }}
                        </Button>
                    </DialogFooter>
                </form>
            </DialogContent>
        </Dialog>

        <!-- 删除病种确认 -->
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
                    <AlertDialogTitle>删除病种？</AlertDialogTitle>
                    <AlertDialogDescription>
                        即将删除「{{
                            pendingDelete?.name
                        }}」，其下所有药物、指标、复诊和相关记录都将一并清理，此操作不可撤销。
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
