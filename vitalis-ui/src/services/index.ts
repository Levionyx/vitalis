/**
 * 服务层工厂。
 *
 * 通过 `VITE_DRIVER` 切换：
 * - 'local'  (默认) 使用 localStorage + Pinia store
 * - 'http'   使用 fetch 调用后端（需设置 VITE_API_BASE_URL）
 */
import type { HealthService } from './types'
import { localHealthService } from './localHealthService'
import { createHttpClient } from '@/api/httpClient'
import { createHttpHealthService } from './httpHealthService'

export * from './types'

let cached: HealthService | null = null

export function useHealthService(): HealthService {
    if (cached) return cached
    const driver = (import.meta.env.VITE_DRIVER ?? 'local') as 'local' | 'http'
    if (driver === 'http') {
        const http = createHttpClient()
        cached = createHttpHealthService(http)
    } else {
        cached = localHealthService
    }
    return cached
}

/** 在测试或登录切换时清空缓存 */
export function resetHealthService() {
    cached = null
}
