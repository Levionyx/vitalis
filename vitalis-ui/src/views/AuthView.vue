<script setup lang="ts">
import { computed, ref } from 'vue'
import { toast } from 'vue-sonner'
import {
    Heart,
    ShieldCheck,
    Bell,
    ChartLine,
    ArrowRight,
    Lock,
    User,
    LogIn,
    UserPlus,
} from 'lucide-vue-next'

import { Button } from '@/components/ui/button'
import { Input } from '@/components/ui/input'
import { Card, CardContent } from '@/components/ui/card'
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

const emit = defineEmits<{
    (e: 'login-success'): void
}>()

type View = 'intro' | 'register' | 'login'
const view = ref<View>('intro')

const { appData } = useAppData()
const { register, login: doLoginRequest } = useUserProfileCrud()

const hasProfile = computed(() => !!appData.value.userProfile)

// ============ 注册表单（直接用 ref，不再走 vee-validate）============
const reg = ref({
    nickname: '',
    password: '',
    confirm: '',
})
const regErrors = ref<Record<string, string>>({})
const submitting = ref(false)

function validateReg(): boolean {
    const e: Record<string, string> = {}
    if (!reg.value.nickname.trim()) e.nickname = '请输入昵称'
    if (reg.value.password.length < 4) e.password = '密码至少 4 位'
    if (reg.value.confirm !== reg.value.password) e.confirm = '两次输入的密码不一致'
    regErrors.value = e
    return Object.keys(e).length === 0
}

async function doRegister() {
    console.log('[register] click fired, nickname=', reg.value.nickname)
    if (submitting.value) return
    if (!validateReg()) {
        console.log('[register] validation failed', regErrors.value)
        toast.error(Object.values(regErrors.value)[0] ?? '请检查表单')
        return
    }
    submitting.value = true
    try {
        // 走 HTTP:明文密码直接发,后端自己 sha256
        // 头像不在此处处理,登录后到"我的"页单独上传
        await register({
            nickname: reg.value.nickname,
            password: reg.value.password,
        })
        console.log('[register] saved profile', appData.value.userProfile?.nickname)
        toast.success('注册成功，欢迎使用')
        emit('login-success')
    } catch (e) {
        console.error('[register] error', e)
        toast.error('注册失败：' + ((e as Error)?.message ?? '请重试'))
    } finally {
        submitting.value = false
    }
}

// ============ 登录表单 ============
// 有本地档案时预填 nickname,没有时让用户手输
const login = ref({
    nickname: appData.value.userProfile?.nickname ?? '',
    password: '',
})
const loginError = ref('')
const loginSubmitting = ref(false)

async function doLogin() {
    console.log('[login] click fired')
    if (loginSubmitting.value) return
    if (!login.value.nickname.trim()) {
        loginError.value = '请输入昵称'
        toast.error(loginError.value)
        return
    }
    if (!login.value.password) {
        loginError.value = '请输入密码'
        toast.error(loginError.value)
        return
    }
    loginSubmitting.value = true
    try {
        await doLoginRequest(login.value.nickname.trim(), login.value.password)
        toast.success('登录成功')
        emit('login-success')
    } catch (e) {
        console.error('[login] error', e)
        loginError.value = (e as Error)?.message ?? '登录失败'
        toast.error(loginError.value)
    } finally {
        loginSubmitting.value = false
    }
}

// ============ 通用 ============
function go(target: View) {
    view.value = target
}

// ============ 切换账号 ============
const switchAsk = ref(false)

function doSwitchAccount() {
    // 清掉当前 userProfile，保留病种/药物/指标/记录等业务数据
    // 新的注册会用同一个 localStorage 槽位，原数据不会丢
    appData.value.userProfile = undefined
    // 清掉本地 session 登录状态
    sessionStorage.removeItem('logged-in')
    switchAsk.value = false
    toast.message('已退出当前账号，可以注册新账号')
    // 表单也清一下，避免上次的输入残留
    reg.value = { nickname: '', password: '', confirm: '' }
    regErrors.value = {}
    go('register')
}

if (hasProfile.value) {
    view.value = 'login'
}
</script>

<template>
    <div
        class="min-h-screen bg-gradient-to-b from-primary/10 via-background to-background flex flex-col"
    >
        <!-- ========== 介绍页 ========== -->
        <div
            v-if="view === 'intro'"
            class="flex-1 flex flex-col items-center justify-center px-8 py-12 text-center gap-8"
        >
            <div
                class="size-20 rounded-3xl bg-primary text-primary-foreground flex items-center justify-center shadow-lg shadow-primary/30"
            >
                <Heart class="size-10" :stroke-width="2.2" />
            </div>
            <div>
                <h1 class="text-3xl font-bold tracking-tight text-balance">健康管家</h1>
                <p class="mt-2 text-muted-foreground text-pretty leading-relaxed">
                    慢性病朋友的随身管理助手，让坚持变得简单
                </p>
            </div>

            <ul class="grid grid-cols-1 gap-3 w-full text-left">
                <li class="flex items-center gap-3 p-3 rounded-xl bg-card border">
                    <div
                        class="size-9 rounded-lg bg-primary/10 text-primary flex items-center justify-center"
                    >
                        <Bell class="size-5" />
                    </div>
                    <div>
                        <p class="text-sm font-medium">每日用药提醒</p>
                        <p class="text-xs text-muted-foreground">到点浏览器通知，库存自动扣减</p>
                    </div>
                </li>
                <li class="flex items-center gap-3 p-3 rounded-xl bg-card border">
                    <div
                        class="size-9 rounded-lg bg-primary/10 text-primary flex items-center justify-center"
                    >
                        <ChartLine class="size-5" />
                    </div>
                    <div>
                        <p class="text-sm font-medium">指标趋势追踪</p>
                        <p class="text-xs text-muted-foreground">折线图 + 正常范围参考</p>
                    </div>
                </li>
                <li class="flex items-center gap-3 p-3 rounded-xl bg-card border">
                    <div
                        class="size-9 rounded-lg bg-primary/10 text-primary flex items-center justify-center"
                    >
                        <ShieldCheck class="size-5" />
                    </div>
                    <div>
                        <p class="text-sm font-medium">数据本地存储</p>
                        <p class="text-xs text-muted-foreground">无需注册账号，支持导入导出备份</p>
                    </div>
                </li>
            </ul>

            <div class="w-full flex flex-col gap-3 mt-4">
                <Button size="lg" @click="go('register')">
                    <UserPlus class="size-4" />
                    注册新账号
                </Button>
                <Button size="lg" variant="outline" @click="go('login')">
                    <LogIn class="size-4" />
                    {{ hasProfile ? `登录 ${appData.userProfile?.nickname}` : '登录已有账号' }}
                </Button>
                <Button
                    v-if="hasProfile"
                    variant="ghost"
                    size="sm"
                    class="text-muted-foreground"
                    @click="switchAsk = true"
                >
                    使用其他账号
                </Button>
            </div>
        </div>

        <!-- ========== 注册页 ========== -->
        <div v-else-if="view === 'register'" class="flex-1 flex flex-col px-6 py-10">
            <Button variant="ghost" class="self-start" @click="go('intro')">← 返回</Button>
            <div class="text-center mt-4 mb-8">
                <h2 class="text-2xl font-bold">创建你的账户</h2>
                <p class="text-sm text-muted-foreground mt-1">账户信息仅保存在本机浏览器</p>
            </div>

            <form class="flex flex-col gap-4 w-full max-w-sm mx-auto" @submit.prevent="doRegister">
                <!-- 注册时不收集头像,登录后到"我的"页单独上传 -->
                <div class="flex flex-col gap-1.5">
                    <label class="text-sm font-medium">昵称</label>
                    <Input
                        v-model="reg.nickname"
                        placeholder="给自己起个名字"
                        autocomplete="nickname"
                    />
                    <p v-if="regErrors.nickname" class="text-xs text-destructive">
                        {{ regErrors.nickname }}
                    </p>
                </div>

                <div class="flex flex-col gap-1.5">
                    <label class="text-sm font-medium">密码</label>
                    <Input
                        v-model="reg.password"
                        type="password"
                        placeholder="至少 4 位"
                        autocomplete="new-password"
                    />
                    <p v-if="regErrors.password" class="text-xs text-destructive">
                        {{ regErrors.password }}
                    </p>
                </div>

                <div class="flex flex-col gap-1.5">
                    <label class="text-sm font-medium">确认密码</label>
                    <Input
                        v-model="reg.confirm"
                        type="password"
                        placeholder="再输入一次"
                        autocomplete="new-password"
                    />
                    <p v-if="regErrors.confirm" class="text-xs text-destructive">
                        {{ regErrors.confirm }}
                    </p>
                </div>

                <!-- 用原生 button 而不是 Button 组件，排除封装问题 -->
                <button
                    type="button"
                    :disabled="submitting"
                    class="mt-2 inline-flex items-center justify-center gap-2 h-12 px-6 rounded-md bg-primary text-primary-foreground text-base font-medium shadow hover:bg-primary/90 active:scale-[0.98] disabled:opacity-50 transition-all cursor-pointer"
                    @click="doRegister"
                >
                    <ArrowRight class="size-4" />
                    {{ submitting ? '处理中…' : '创建并进入' }}
                </button>
            </form>
        </div>

        <!-- ========== 登录页 ========== -->
        <div v-else class="flex-1 flex flex-col px-6 py-10">
            <Button variant="ghost" class="self-start" @click="go('intro')">← 返回</Button>
            <div class="text-center mt-4 mb-8">
                <h2 class="text-2xl font-bold">
                    {{ hasProfile ? `欢迎回来，${appData.userProfile?.nickname}` : '登录已有账号' }}
                </h2>
                <p class="text-sm text-muted-foreground mt-1">
                    {{ hasProfile ? '输入密码解锁' : '输入昵称和密码登录' }}
                </p>
            </div>

            <form class="flex flex-col gap-4 w-full max-w-sm mx-auto" @submit.prevent="doLogin">
                <Card>
                    <CardContent class="pt-6 flex flex-col gap-3">
                        <div class="flex flex-col gap-1.5">
                            <label class="text-sm font-medium">昵称</label>
                            <div class="relative">
                                <User
                                    class="size-4 absolute left-3 top-1/2 -translate-y-1/2 text-muted-foreground"
                                />
                                <Input
                                    v-model="login.nickname"
                                    placeholder="请输入昵称"
                                    class="pl-9"
                                    autocomplete="username"
                                    :disabled="hasProfile"
                                />
                            </div>
                        </div>
                        <div class="flex flex-col gap-1.5">
                            <label class="text-sm font-medium">密码</label>
                            <div class="relative">
                                <Lock
                                    class="size-4 absolute left-3 top-1/2 -translate-y-1/2 text-muted-foreground"
                                />
                                <Input
                                    v-model="login.password"
                                    type="password"
                                    placeholder="请输入密码"
                                    class="pl-9"
                                    autocomplete="current-password"
                                />
                            </div>
                            <p v-if="loginError" class="text-xs text-destructive">
                                {{ loginError }}
                            </p>
                        </div>
                    </CardContent>
                </Card>

                <button
                    type="button"
                    :disabled="loginSubmitting"
                    class="inline-flex items-center justify-center gap-2 h-12 px-6 rounded-md bg-primary text-primary-foreground text-base font-medium shadow hover:bg-primary/90 active:scale-[0.98] disabled:opacity-50 transition-all cursor-pointer"
                    @click="doLogin"
                >
                    <ArrowRight class="size-4" />
                    {{ loginSubmitting ? '验证中…' : '登录' }}
                </button>

                <div class="w-full flex items-center gap-3 text-xs text-muted-foreground mt-2">
                    <div class="flex-1 h-px bg-border" />
                    <span>其他操作</span>
                    <div class="flex-1 h-px bg-border" />
                </div>
                <Button
                    variant="ghost"
                    size="sm"
                    class="text-muted-foreground"
                    @click="switchAsk = true"
                >
                    <LogIn class="size-4" />
                    使用其他账号
                </Button>
            </form>
        </div>

        <!-- ========== 切换账号确认弹窗 ========== -->
        <AlertDialog v-model:open="switchAsk">
            <AlertDialogContent>
                <AlertDialogHeader>
                    <AlertDialogTitle>切换账号？</AlertDialogTitle>
                    <AlertDialogDescription>
                        将清空当前登录账号「{{
                            appData.userProfile?.nickname
                        }}」，下次进入时需要重新注册或登录。
                        <br />
                        <br />
                        <span class="text-foreground/80">
                            已录入的病种、药物、指标、记录等数据会保留在本机
                        </span>
                        ，新账号会接管同一份数据。
                    </AlertDialogDescription>
                </AlertDialogHeader>
                <AlertDialogFooter>
                    <AlertDialogCancel>取消</AlertDialogCancel>
                    <AlertDialogAction @click="doSwitchAccount">确认切换</AlertDialogAction>
                </AlertDialogFooter>
            </AlertDialogContent>
        </AlertDialog>
    </div>
</template>
