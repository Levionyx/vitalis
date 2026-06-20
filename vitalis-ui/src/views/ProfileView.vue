<script setup lang="ts">
import { computed, ref } from 'vue'
import { useRouter } from 'vue-router'
import { differenceInCalendarDays } from 'date-fns'
import { Bell, LogOut, Pencil, Settings, Flame } from 'lucide-vue-next'
import { toast } from 'vue-sonner'

import { Card, CardContent } from '@/components/ui/card'
import { Button } from '@/components/ui/button'
import { Avatar, AvatarImage, AvatarFallback } from '@/components/ui/avatar'
import { Badge } from '@/components/ui/badge'
import { Switch } from '@/components/ui/switch'
import {
    Dialog,
    DialogContent,
    DialogDescription,
    DialogFooter,
    DialogHeader,
    DialogTitle,
} from '@/components/ui/dialog'
import { Input } from '@/components/ui/input'
import { Label } from '@/components/ui/label'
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
import { useUserProfileCrud } from '@/composables/useUserProfileCrud'
import { useReminders } from '@/composables/useReminders'
import { useStreak } from '@/composables/useStreak'
import { useSessionStorage } from '@vueuse/core'
import { useHealthService } from '@/services'
import { compressImage } from '@/lib/image'
import { fullAvatarUrl } from '@/api/upload'

const router = useRouter()
const { appData } = useAppData()
const profileCrud = useUserProfileCrud()
const healthSvc = useHealthService()
const { permission, requestPermission } = useReminders()
const streak = useStreak(
    () => appData.value.medications,
    () => appData.value.medicationLogs,
)

const isLoggedIn = useSessionStorage<boolean>('logged-in', false)

const appVersion = import.meta.env.VITE_APP_VERSION || '0.1.0'

// 通知总开关（保存在 localStorage）
const reminderEnabled = useSessionStorage<boolean>('reminder-enabled', true)

// =========== 统计 ===========
const totalMedDays = computed(() => {
    // 累计打卡天数 = 有 taken 记录的不同日期数
    return new Set(appData.value.medicationLogs.filter((l) => l.taken).map((l) => l.date)).size
})

const monthRate = computed(() => streak.monthAdherence())
const recordsCount = computed(() => appData.value.healthRecords.length)
const doneAppts = computed(() => appData.value.appointments.filter((a) => a.completed).length)
const longest = computed(() => streak.longest())
const current = computed(() => streak.current())

const createdDays = computed(() => {
    const t = appData.value.userProfile?.createdAt
    if (!t) return 0
    return differenceInCalendarDays(new Date(), new Date(t))
})

// =========== 编辑资料 ===========
const editOpen = ref(false)
const editForm = ref({
    nickname: '',
    password: '',
    oldPassword: '',
    avatar: '', // 相对路径或空
    avatarPreview: '', // 给 <img> 用的完整 URL
})
const editSubmitting = ref(false)
const avatarUploading = ref(false)

/** 头像完整 URL(给 <img :src> 用) */
const currentAvatarUrl = computed(() => fullAvatarUrl(appData.value.userProfile?.avatar) ?? '')

/** 编辑弹窗内显示的预览 */
const editAvatarUrl = computed(
    () => editForm.value.avatarPreview || fullAvatarUrl(editForm.value.avatar) || '',
)

function openEdit() {
    editForm.value = {
        nickname: appData.value.userProfile?.nickname ?? '',
        password: '',
        oldPassword: '',
        avatar: appData.value.userProfile?.avatar ?? '',
        avatarPreview: '',
    }
    editOpen.value = true
}

async function onPickAvatar(e: Event) {
    const file = (e.target as HTMLInputElement).files?.[0]
    if (!file) return
    if (file.size > 5 * 1024 * 1024) {
        toast.error('图片不能超过 5MB')
        return
    }
    avatarUploading.value = true
    try {
        // 1) 压缩
        const compressed = await compressImage(file, { maxSize: 256, quality: 0.85 })
        // 2) 立即显示预览
        editForm.value.avatarPreview = URL.createObjectURL(compressed)
        // 3) 上传到后端
        const updated = await healthSvc.uploadAvatar(compressed)
        // 4) 把后端返回的 user 同步到 store
        appData.value.userProfile = {
            ...appData.value.userProfile!,
            ...updated,
        }
        editForm.value.avatar = updated.avatar ?? ''
        toast.success('头像已更新')
    } catch (err) {
        console.error('[avatar.upload] error', err)
        toast.error('上传失败：' + ((err as Error)?.message ?? '请重试'))
        editForm.value.avatarPreview = ''
    } finally {
        avatarUploading.value = false
    }
}

async function submitEdit(e: Event) {
    e.preventDefault()
    if (editSubmitting.value) return

    if (!editForm.value.nickname.trim()) {
        toast.error('请输入昵称')
        return
    }
    if (editForm.value.password) {
        if (editForm.value.password.length < 4) {
            toast.error('新密码至少 4 位')
            return
        }
        if (!editForm.value.oldPassword) {
            toast.error('请输入原密码')
            return
        }
        if (editForm.value.password === editForm.value.oldPassword) {
            toast.error('新密码不能与原密码相同')
            return
        }
    }

    editSubmitting.value = true
    try {
        await profileCrud.updateProfile({
            nickname: editForm.value.nickname.trim(),
            password: editForm.value.password || undefined,
            oldPassword: editForm.value.oldPassword || undefined,
        })
        toast.success('资料已更新')
        editOpen.value = false
    } catch (err) {
        console.error('[profile.update] error', err)
        toast.error('更新失败：' + ((err as Error)?.message ?? '请重试'))
    } finally {
        editSubmitting.value = false
    }
}

async function onToggleReminder(v: boolean) {
    reminderEnabled.value = v
    if (v) {
        const result = await requestPermission()
        if (result !== 'granted') {
            toast.warning('浏览器通知未授权，请在浏览器设置中开启')
            reminderEnabled.value = false
        } else {
            toast.success('用药提醒已开启')
        }
    } else {
        toast.message('用药提醒已关闭')
    }
}

// =========== 退出 / 重置 ===========
const resetOpen = ref(false)

async function doLogout() {
    await profileCrud.logout() // 调后端 + 清 sessionStorage + 清 userProfile
    isLoggedIn.value = false
    toast.success('已退出登录')
}

function doReset() {
    // 不依赖 window：直接调 store import
    import('@/stores/appData').then((m) => {
        m.useAppDataStore().resetAllData()
        toast.success('所有数据已重置')
        resetOpen.value = false
        isLoggedIn.value = false
    })
}
</script>

<template>
    <div class="flex flex-col gap-4 px-4 pt-6 pb-4">
        <!-- 顶部用户信息 -->
        <Card>
            <CardContent class="pt-4 pb-4 flex items-center gap-4">
                <button class="cursor-pointer" @click="openEdit">
                    <Avatar size="lg" class="ring-2 ring-primary/30">
                        <AvatarImage v-if="currentAvatarUrl" :src="currentAvatarUrl" />
                        <AvatarFallback>
                            {{ appData.userProfile?.nickname?.slice(0, 1) ?? '我' }}
                        </AvatarFallback>
                    </Avatar>
                </button>
                <div class="flex-1 min-w-0">
                    <p class="font-semibold text-lg truncate">
                        {{ appData.userProfile?.nickname ?? '未设置昵称' }}
                    </p>
                    <p class="text-xs text-muted-foreground">已陪伴你 {{ createdDays }} 天</p>
                </div>
                <Button size="icon" variant="ghost" @click="openEdit">
                    <Pencil class="size-4" />
                </Button>
            </CardContent>
        </Card>

        <!-- 快捷入口 -->
        <Card class="cursor-pointer" @click="router.push({ name: 'settings' })">
            <CardContent class="pt-4 pb-4 flex items-center gap-3">
                <div
                    class="size-9 rounded-lg bg-primary/10 text-primary flex items-center justify-center"
                >
                    <Settings class="size-5" />
                </div>
                <div class="flex-1">
                    <p class="text-sm font-medium">病种与数据管理</p>
                    <p class="text-xs text-muted-foreground">管理病种、药物、指标、数据导入导出</p>
                </div>
                <Badge variant="secondary">进入</Badge>
            </CardContent>
        </Card>

        <!-- 数据统计 -->
        <Card>
            <CardContent class="pt-4 pb-4">
                <p class="text-sm font-semibold mb-3">数据统计</p>
                <div class="grid grid-cols-2 gap-3">
                    <div class="rounded-lg bg-muted/60 p-3">
                        <p class="text-xs text-muted-foreground">累计打卡</p>
                        <p class="text-xl font-bold mt-1">
                            {{ totalMedDays }}
                            <span class="text-xs font-normal text-muted-foreground">天</span>
                        </p>
                    </div>
                    <div class="rounded-lg bg-muted/60 p-3">
                        <p class="text-xs text-muted-foreground">本月依从率</p>
                        <p class="text-xl font-bold mt-1 text-primary">{{ monthRate }}%</p>
                    </div>
                    <div class="rounded-lg bg-muted/60 p-3">
                        <p class="text-xs text-muted-foreground">当前连续</p>
                        <p class="text-xl font-bold mt-1">
                            {{ current }}
                            <span class="text-xs font-normal text-muted-foreground">天</span>
                        </p>
                    </div>
                    <div class="rounded-lg bg-muted/60 p-3">
                        <p class="text-xs text-muted-foreground">历史最长</p>
                        <p class="text-xl font-bold mt-1">
                            {{ longest }}
                            <span class="text-xs font-normal text-muted-foreground">天</span>
                        </p>
                    </div>
                    <div class="rounded-lg bg-muted/60 p-3">
                        <p class="text-xs text-muted-foreground">检测记录</p>
                        <p class="text-xl font-bold mt-1">
                            {{ recordsCount }}
                            <span class="text-xs font-normal text-muted-foreground">条</span>
                        </p>
                    </div>
                    <div class="rounded-lg bg-muted/60 p-3">
                        <p class="text-xs text-muted-foreground">已完成复诊</p>
                        <p class="text-xl font-bold mt-1">
                            {{ doneAppts }}
                            <span class="text-xs font-normal text-muted-foreground">次</span>
                        </p>
                    </div>
                </div>
            </CardContent>
        </Card>

        <!-- 提醒开关 -->
        <Card>
            <CardContent class="pt-4 pb-4 flex items-center gap-3">
                <div
                    class="size-9 rounded-lg bg-primary/10 text-primary flex items-center justify-center"
                >
                    <Bell class="size-5" />
                </div>
                <div class="flex-1">
                    <p class="text-sm font-medium">用药提醒</p>
                    <p class="text-xs text-muted-foreground">
                        权限状态：
                        <Badge v-if="permission === 'granted'" variant="success">已授权</Badge>
                        <Badge v-else-if="permission === 'denied'" variant="destructive">
                            已拒绝
                        </Badge>
                        <Badge v-else variant="secondary">未授权</Badge>
                    </p>
                </div>
                <Switch :model-value="reminderEnabled" @update:model-value="onToggleReminder" />
            </CardContent>
        </Card>

        <!-- 重置 / 退出 -->
        <Card>
            <CardContent class="pt-2 pb-2 divide-y">
                <button
                    class="w-full flex items-center gap-3 py-3 text-left text-sm"
                    @click="resetOpen = true"
                >
                    <Flame class="size-4 text-destructive" />
                    <span class="flex-1 text-destructive">重置所有数据</span>
                    <span class="text-xs text-muted-foreground">不可恢复</span>
                </button>
                <button
                    class="w-full flex items-center gap-3 py-3 text-left text-sm"
                    @click="doLogout"
                >
                    <LogOut class="size-4 text-muted-foreground" />
                    <span class="flex-1">退出登录</span>
                </button>
            </CardContent>
        </Card>

        <p class="text-center text-xs text-muted-foreground">
            健康管家 v{{ appVersion }} · 数据保存在本机浏览器
        </p>

        <!-- 编辑资料 -->
        <Dialog v-model:open="editOpen">
            <DialogContent>
                <DialogHeader>
                    <DialogTitle>编辑个人资料</DialogTitle>
                    <DialogDescription>修改昵称、密码、头像（同步保存到云端）</DialogDescription>
                </DialogHeader>
                <form class="flex flex-col gap-3" @submit="submitEdit">
                    <div class="flex justify-center">
                        <label class="cursor-pointer">
                            <Avatar size="lg" class="ring-2 ring-primary/30">
                                <AvatarImage v-if="editAvatarUrl" :src="editAvatarUrl" />
                                <AvatarFallback>
                                    {{ editForm.nickname?.slice(0, 1) }}
                                </AvatarFallback>
                            </Avatar>
                            <input
                                type="file"
                                accept="image/*"
                                class="hidden"
                                :disabled="avatarUploading"
                                @change="onPickAvatar"
                            />
                        </label>
                        <p v-if="avatarUploading" class="text-xs text-muted-foreground mt-1">
                            上传中...
                        </p>
                    </div>
                    <div class="grid gap-1.5">
                        <Label>昵称</Label>
                        <Input v-model="editForm.nickname" required />
                    </div>
                    <div class="grid gap-1.5">
                        <Label>原密码（改密码时必填）</Label>
                        <Input
                            v-model="editForm.oldPassword"
                            type="password"
                            placeholder="不修改密码则留空"
                            autocomplete="current-password"
                        />
                    </div>
                    <div class="grid gap-1.5">
                        <Label>新密码（留空则不修改）</Label>
                        <Input
                            v-model="editForm.password"
                            type="password"
                            placeholder="至少 4 位"
                            autocomplete="new-password"
                        />
                    </div>
                    <DialogFooter class="mt-2">
                        <Button type="button" variant="outline" @click="editOpen = false">
                            取消
                        </Button>
                        <Button type="submit" :disabled="editSubmitting">
                            {{ editSubmitting ? '保存中…' : '保存' }}
                        </Button>
                    </DialogFooter>
                </form>
            </DialogContent>
        </Dialog>

        <!-- 重置确认 -->
        <AlertDialog v-model:open="resetOpen">
            <AlertDialogContent>
                <AlertDialogHeader>
                    <AlertDialogTitle>重置所有数据？</AlertDialogTitle>
                    <AlertDialogDescription>
                        这将清空你账户下的所有病种、药物、指标、记录和复诊，仅保留本机登录账号。此操作不可撤销。
                    </AlertDialogDescription>
                </AlertDialogHeader>
                <AlertDialogFooter>
                    <AlertDialogCancel>取消</AlertDialogCancel>
                    <AlertDialogAction @click="doReset">确认重置</AlertDialogAction>
                </AlertDialogFooter>
            </AlertDialogContent>
        </AlertDialog>
    </div>
</template>
