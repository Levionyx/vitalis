/**
 * 文件上传工具(头像)—— axios 版。
 *
 * <p>区别于 httpClient:走 multipart/form-data。
 * 直接用 axios.create() 创建独立实例,避免被 httpClient 的 JSON 拦截器影响。
 */

import axios from 'axios'
import { getAccessToken } from './auth'

export class UploadError extends Error {
    constructor(
        public code: number,
        message: string,
    ) {
        super(message)
        this.name = 'UploadError'
    }
}

const baseURL = import.meta.env.VITE_API_BASE_URL ?? '/api'

// 独立的 axios 实例,不带 JSON 拦截器
const uploadClient = axios.create({
    baseURL,
    timeout: 30_000, // 上传给 30 秒
})

// 上传请求拦截器:加 token
uploadClient.interceptors.request.use((config) => {
    const token = getAccessToken()
    if (token) {
        config.headers.set('Authorization', `Bearer ${token}`)
    }
    return config
})

// 上传响应拦截器:统一拆 ApiResult
uploadClient.interceptors.response.use(
    (response) => {
        const payload = response.data
        if (payload && typeof payload === 'object' && 'code' in payload) {
            if (payload.code === 0) {
                return payload.data // 拆开 data
            }
            return Promise.reject(
                new UploadError(payload.code as number, payload.message ?? '上传失败'),
            )
        }
        return payload
    },
    (err) => {
        if (err.code === 'ECONNABORTED' || err.message?.includes('timeout')) {
            return Promise.reject(new UploadError(0, '上传超时(30s)'))
        }
        return Promise.reject(new UploadError(0, `上传失败: ${err.message}`))
    },
)

/**
 * 上传头像到 {@code POST /me/avatar}。
 *
 * @param file 压缩后的 File 对象
 * @returns 头像 URL,形如 {@code /uploads/avatars/user-xxx.jpg}
 */
export async function uploadAvatar(file: File): Promise<string> {
    const data = await uploadFile<{ avatar: string }>('/me/avatar', file)
    return data.avatar
}

/**
 * 通用 multipart 上传 —— 给任意端点上传文件。
 *
 * <p>使用示例:
 * <pre>
 * const user = await uploadFile&lt;UserProfile&gt;('/me/avatar', file)
 * </pre>
 *
 * @param path 后端路径(会自动拼上 baseURL)
 * @param file 要上传的 File
 * @param fieldName form 字段名,默认 {@code file}
 * @returns 后端 ApiResult 里的 data
 */
export async function uploadFile<T = unknown>(
    path: string,
    file: File,
    fieldName = 'file',
): Promise<T> {
    const formData = new FormData()
    formData.append(fieldName, file)

    // axios 会自动识别 FormData 并设置 multipart Content-Type
    // 拦截器已经把 ApiResult 拆开,这里 res.data 直接是 T
    return uploadClient.post<T>(path, formData) as unknown as Promise<T>
}

/**
 * 把后端返回的相对 URL(如 {@code /uploads/avatars/x.jpg})
 * 拼成浏览器可访问的完整 URL。
 */
export function fullAvatarUrl(path: string | null | undefined): string | null {
    if (!path) return null
    if (path.startsWith('http')) return path
    if (path.startsWith('data:')) return path // 兼容老 dataURL
    // baseURL 形如 http://localhost:8080/api
    // 去掉 /api,再加 path
    const origin = baseURL.replace(/\/api\/?$/, '')
    return `${origin}${path}`
}
