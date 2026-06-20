<script setup lang="ts">
import { ref } from 'vue'
import { Download, Upload, FileJson, RotateCcw } from 'lucide-vue-next'
import { toast } from 'vue-sonner'

import { Card, CardContent } from '@/components/ui/card'
import { Button } from '@/components/ui/button'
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

import { useHealthService } from '@/services'

const svc = useHealthService()
const fileInput = ref<HTMLInputElement | null>(null)
const resetOpen = ref(false)
const importing = ref(false)
const exporting = ref(false)

async function doExport() {
    if (exporting.value) return
    exporting.value = true
    try {
        const data = await svc.exportAll()
        const json = JSON.stringify(data, null, 2)
        const blob = new Blob([json], { type: 'application/json' })
        const url = URL.createObjectURL(blob)
        const a = document.createElement('a')
        const ts = new Date().toISOString().replace(/[:.]/g, '-').slice(0, 19)
        a.href = url
        a.download = `health-tracker-backup-${ts}.json`
        a.click()
        URL.revokeObjectURL(url)
        toast.success('已导出备份文件')
    } catch (e) {
        console.error('[export] error', e)
        toast.error('导出失败:' + ((e as Error)?.message ?? '请重试'))
    } finally {
        exporting.value = false
    }
}

function triggerImport() {
    fileInput.value?.click()
}

async function onFile(e: Event) {
    const file = (e.target as HTMLInputElement).files?.[0]
    if (!file || importing.value) return
    importing.value = true
    try {
        const text = await file.text()
        const data = JSON.parse(text)
        await svc.importAll(data)
        toast.success('已成功导入数据')
        // 强制重新拉全部数据
        window.location.reload()
    } catch (err) {
        console.error('[import] error', err)
        toast.error('导入失败:' + ((err as Error)?.message ?? '请检查文件格式'))
    } finally {
        importing.value = false
        ;(e.target as HTMLInputElement).value = ''
    }
}

async function doReset() {
    try {
        await svc.resetAll()
        toast.success('数据已重置')
        window.location.reload()
    } catch (err) {
        console.error('[reset] error', err)
        toast.error('重置失败:' + ((err as Error)?.message ?? '请重试'))
    } finally {
        resetOpen.value = false
    }
}
</script>

<template>
    <Card>
        <CardContent class="pt-4 pb-4">
            <div class="flex items-center gap-3 mb-3">
                <div
                    class="size-9 rounded-lg bg-primary/10 text-primary flex items-center justify-center"
                >
                    <FileJson class="size-5" />
                </div>
                <div>
                    <p class="text-sm font-semibold">数据备份与恢复</p>
                    <p class="text-xs text-muted-foreground">从云端导出 / 导入(覆盖当前数据)</p>
                </div>
            </div>
            <div class="grid grid-cols-2 gap-2">
                <Button variant="outline" :disabled="exporting" @click="doExport">
                    <Download class="size-4" />
                    {{ exporting ? '导出中…' : '导出' }}
                </Button>
                <Button variant="outline" :disabled="importing" @click="triggerImport">
                    <Upload class="size-4" />
                    {{ importing ? '导入中…' : '导入' }}
                </Button>
            </div>
            <input
                ref="fileInput"
                type="file"
                accept="application/json"
                class="hidden"
                @change="onFile"
            />
            <Button
                variant="ghost"
                size="sm"
                class="w-full mt-2 text-destructive hover:text-destructive"
                @click="resetOpen = true"
            >
                <RotateCcw class="size-4" />
                清空所有业务数据(保留账号)
            </Button>
        </CardContent>
    </Card>

    <!-- 重置确认 -->
    <AlertDialog v-model:open="resetOpen">
        <AlertDialogContent>
            <AlertDialogHeader>
                <AlertDialogTitle>确认清空所有数据?</AlertDialogTitle>
                <AlertDialogDescription>
                    将删除你账号下所有病种、药物、指标、记录、复诊和打卡日志,仅保留账号本身。此操作不可撤销。
                </AlertDialogDescription>
            </AlertDialogHeader>
            <AlertDialogFooter>
                <AlertDialogCancel>取消</AlertDialogCancel>
                <AlertDialogAction @click="doReset">确认清空</AlertDialogAction>
            </AlertDialogFooter>
        </AlertDialogContent>
    </AlertDialog>
</template>
