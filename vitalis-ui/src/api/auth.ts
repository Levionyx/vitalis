/**
 * 鉴权 token 持久化工具。
 *
 * <p>字段约定:
 * <ul>
 *   <li>{@code access-token}  — HttpClient 读取(Authorization 头)</li>
 *   <li>{@code refresh-token} — HttpClient 在 401 时调用 /auth/refresh</li>
 *   <li>{@code user-id}       — 业务可能用到(当前 userId)</li>
 * </ul>
 *
 * <p>使用 sessionStorage 而非 localStorage:
 * 关掉浏览器 tab 即清空,更接近"会话"语义,降低 token 泄露风险。
 */

const KEY_ACCESS = 'access-token'
const KEY_REFRESH = 'refresh-token'
const KEY_USER_ID = 'user-id'

export interface AuthTokens {
    accessToken: string
    refreshToken: string
    userId: string
}

export function saveTokens(t: AuthTokens): void {
    sessionStorage.setItem(KEY_ACCESS, t.accessToken)
    sessionStorage.setItem(KEY_REFRESH, t.refreshToken)
    sessionStorage.setItem(KEY_USER_ID, t.userId)
}

export function getAccessToken(): string | null {
    return sessionStorage.getItem(KEY_ACCESS)
}

export function getRefreshToken(): string | null {
    return sessionStorage.getItem(KEY_REFRESH)
}

export function getUserId(): string | null {
    return sessionStorage.getItem(KEY_USER_ID)
}

export function clearTokens(): void {
    sessionStorage.removeItem(KEY_ACCESS)
    sessionStorage.removeItem(KEY_REFRESH)
    sessionStorage.removeItem(KEY_USER_ID)
}
