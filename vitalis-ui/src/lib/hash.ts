/**
 * 基于 SubtleCrypto 的 SHA-256 哈希。
 * 仅用于本地密码存储（不替代真实鉴权）。
 */
export async function sha256(input: string): Promise<string> {
    if (typeof window === 'undefined' || !window.crypto?.subtle) {
        // SSR / 旧浏览器降级：简易 hash，避免崩溃
        let h = 0
        for (let i = 0; i < input.length; i++) {
            h = (h << 5) - h + input.charCodeAt(i)
            h |= 0
        }
        return `fallback-${(h >>> 0).toString(16)}`
    }
    const enc = new TextEncoder().encode(input)
    const buf = await window.crypto.subtle.digest('SHA-256', enc)
    return Array.from(new Uint8Array(buf))
        .map((b) => b.toString(16).padStart(2, '0'))
        .join('')
}
