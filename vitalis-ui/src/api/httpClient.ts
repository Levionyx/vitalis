/**
 * 基于 axios 的 HTTP 客户端。
 *
 * <p>特性:
 * <ul>
 *   <li>自动 baseURL / Authorization 注入(基于 sessionStorage 的 token)</li>
 *   <li>统一响应解析(后端约定 {@code { code, data, message }})</li>
 *   <li>统一错误处理(网络错误 / 超时 / 业务码)</li>
 *   <li>外部 API 跟之前 fetch 版完全一样(无破坏性改动)</li>
 * </ul>
 *
 * <p>相比 fetch 版的优势:
 * <ul>
 *   <li>拦截器机制 — token 注入 / 401 自动 refresh 集中处理</li>
 *   <li>超时配置 — 不用手写 AbortController</li>
 *   <li>错误信息更丰富 — AxiosError 含 response / request / config</li>
 *   <li>浏览器 / Node 通用 — 后续若做 SSR 不用换库</li>
 * </ul>
 */

import axios, { type AxiosError, type AxiosInstance, type AxiosRequestConfig } from 'axios'
import type { ApiResult } from '@/lib/types'

export interface HttpClientOptions {
    baseURL?: string
    getToken?: () => string | null
    /** 业务错误回调(401 / 409 / 50000 等) */
    onError?: (msg: string, code: number) => void
}

export class HttpError extends Error {
    constructor(
        public code: number,
        message: string,
        public payload?: unknown,
        public httpStatus?: number,
    ) {
        super(message)
        this.name = 'HttpError'
    }
}

export function createHttpClient(opts: HttpClientOptions = {}) {
    const baseURL = opts.baseURL ?? import.meta.env.VITE_API_BASE_URL ?? '/api'
    const getToken = opts.getToken ?? (() => sessionStorage.getItem('access-token'))

    // 创建 axios 实例
    const instance: AxiosInstance = axios.create({
        baseURL,
        timeout: 10_000, // 10 秒超时
        headers: {
            'Content-Type': 'application/json',
        },
    })

    // ===== 请求拦截器:自动注入 token =====
    instance.interceptors.request.use(
        (config) => {
            const token = getToken()
            if (token) {
                config.headers.set('Authorization', `Bearer ${token}`)
            }
            return config
        },
        (err) => Promise.reject(err),
    )

    // ===== 响应拦截器:统一处理 ApiResult 和错误 =====
    instance.interceptors.response.use(
        // 成功:code === 0 → 拆掉包装,放到 response.data 里;否则视为业务错误
        (response) => {
            const payload = response.data as ApiResult<unknown> | undefined
            // 如果后端返回的不是 ApiResult 包装(比如直接返回数组/对象),就放行
            if (!payload || typeof payload !== 'object' || !('code' in payload)) {
                return response
            }
            if (payload.code === 0) {
                // 关键:把 unwrap 后的 data 放回 response.data,而不是直接 return payload.data
                return { ...response, data: payload.data }
            }
            // 业务错误:code !== 0
            const msg = payload.message ?? '业务错误'
            opts.onError?.(msg, payload.code)
            return Promise.reject(new HttpError(payload.code, msg, payload, response.status))
        },
        // 失败:网络/超时/HTTP 状态码非 2xx
        (err: AxiosError<ApiResult<unknown>>) => {
            // 后端业务错误被包成 200 + code !== 0 时,上面已经处理,这里不会进
            if (err.response) {
                const { status, data } = err.response
                // 如果后端 4xx/5xx 但 body 还是 ApiResult 包装,提取业务码
                if (data && typeof data === 'object' && 'code' in data) {
                    const msg = data.message ?? `HTTP ${status}`
                    opts.onError?.(msg, data.code as number)
                    return Promise.reject(new HttpError(data.code as number, msg, data, status))
                }
                opts.onError?.(err.message, status)
                return Promise.reject(new HttpError(status, err.message, data, status))
            }
            // 网络层 / 超时
            if (err.code === 'ECONNABORTED' || err.message.includes('timeout')) {
                return Promise.reject(new HttpError(0, '请求超时(10s)'))
            }
            return Promise.reject(new HttpError(0, `网络错误: ${err.message}`))
        },
    )

    /**
     * 统一封装。axios 返回的 data 字段已经是 payload.data(由拦截器拆包)。
     */
    async function request<T>(
        method: string,
        path: string,
        body?: unknown,
        config?: AxiosRequestConfig,
    ): Promise<T> {
        const res = await instance.request<T>({
            method,
            url: path,
            data: body,
            ...config,
        })
        return res.data
    }

    return {
        get: <T>(path: string, config?: AxiosRequestConfig) =>
            request<T>('GET', path, undefined, config),
        post: <T>(path: string, body?: unknown, config?: AxiosRequestConfig) =>
            request<T>('POST', path, body, config),
        put: <T>(path: string, body?: unknown, config?: AxiosRequestConfig) =>
            request<T>('PUT', path, body, config),
        patch: <T>(path: string, body?: unknown, config?: AxiosRequestConfig) =>
            request<T>('PATCH', path, body, config),
        del: <T>(path: string, config?: AxiosRequestConfig) =>
            request<T>('DELETE', path, undefined, config),
        /** 暴露底层 axios 实例,方便个别特殊场景(multipart / 自定义 header) */
        raw: instance,
    }
}

export type HttpClient = ReturnType<typeof createHttpClient>
