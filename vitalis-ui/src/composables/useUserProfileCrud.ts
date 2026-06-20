import { useAppDataStore } from '@/stores/appData'
import { useHealthService } from '@/services'
import { clearTokens, saveTokens, type AuthTokens } from '@/api/auth'
import type { UserProfile } from '@/lib/types'

export interface ProfileInput {
    nickname: string
    password: string
}

/** 资料修改入参。所有字段都可选,但至少有 1 个非密码字段,或同时给 password+oldPassword */
export interface ProfileUpdateInput {
    nickname?: string
    /** 新密码 */
    password?: string
    /** 原密码,改密码时必填 */
    oldPassword?: string
}

/**
 * 用户档案 CRUD —— HTTP 实现。
 *
 * <p>头像改用 {@code POST /me/avatar}(multipart)上传,
 * 不再走 base64 字符串;业务接口只关心昵称 / 密码。
 */
export function useUserProfileCrud() {
    const store = useAppDataStore()
    const svc = useHealthService()

    /** 注册并自动登录(注册时不带头像,头像在登录后单独上传) */
    async function register(input: ProfileInput): Promise<UserProfile> {
        const res = await svc.register({
            nickname: input.nickname.trim(),
            password: input.password,
        })
        applyAuth(res, input.password)
        return store.appData.userProfile!
    }

    /** 登录 */
    async function login(nickname: string, password: string): Promise<UserProfile> {
        const res = await svc.login({ nickname: nickname.trim(), password })
        applyAuth(res, password)
        return store.appData.userProfile!
    }

    /**
     * 修改资料(昵称 / 密码)。
     * 头像改用 {@code uploadAvatar} 单独上传。
     */
    async function updateProfile(input: ProfileUpdateInput): Promise<UserProfile> {
        const updated = await svc.updateProfile({
            nickname: input.nickname?.trim() || undefined,
            password: input.password,
            oldPassword: input.oldPassword,
        })
        if (store.appData.userProfile) {
            store.appData.userProfile = {
                ...store.appData.userProfile,
                nickname: updated.nickname,
                avatar: updated.avatar,
            }
        }
        return store.appData.userProfile!
    }

    /**
     * 校验密码(用于登录页 / 敏感操作二次校验)。
     * HTTP 模式下调后端 {@code /me/verify-password}。
     * 若用户未登录(没有 userId),降级为本地 false。
     */
    async function verifyPassword(plain: string): Promise<boolean> {
        if (!getUserIdFromStore()) return false
        return svc.verifyPassword(plain)
    }

    /** 登出:通知后端 + 清 token + 清档案 */
    async function logout(): Promise<void> {
        try {
            await svc.logout()
        } catch {
            // 即便后端 logout 失败,本地也要清掉
        }
        clearTokens()
        store.appData.userProfile = undefined
    }

    return { register, login, updateProfile, verifyPassword, logout }

    /* ========== helpers ========== */

    function applyAuth(
        res: { user: UserProfile; accessToken: string; refreshToken: string },
        rawPassword: string,
    ): void {
        const tokens: AuthTokens = {
            accessToken: res.accessToken,
            refreshToken: res.refreshToken,
            userId: res.user.id,
        }
        saveTokens(tokens)
        store.appData.userProfile = {
            id: res.user.id,
            nickname: res.user.nickname,
            password: rawPassword,
            avatar: res.user.avatar,
            createdAt: res.user.createdAt,
        }
    }

    function getUserIdFromStore(): string | null {
        return sessionStorage.getItem('user-id')
    }
}
