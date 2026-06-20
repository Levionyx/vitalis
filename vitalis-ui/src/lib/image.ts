/**
 * 客户端图片压缩(头像专用)。
 *
 * <p>压缩策略:canvas 缩放到最大边长 {@code maxSize} 后输出 JPEG,
 * 把 30MB 的原图压到 ~50KB,大幅减少上传流量和后端存储。
 *
 * <p>为什么不用 OffscreenCanvas:浏览器兼容性,Safari 仍需 HTMLCanvasElement。
 */

export interface CompressOptions {
    /** 最长边的目标像素(默认 256) */
    maxSize?: number
    /** JPEG 质量 0-1(默认 0.85) */
    quality?: number
    /** 输出 mime,默认 image/jpeg */
    mimeType?: string
}

export async function compressImage(file: File, opts: CompressOptions = {}): Promise<File> {
    const maxSize = opts.maxSize ?? 256
    const quality = opts.quality ?? 0.85
    const mimeType = opts.mimeType ?? 'image/jpeg'

    // 1) load image
    const bitmap = await loadBitmap(file)
    const { width, height } = scaleTo(bitmap.width, bitmap.height, maxSize)

    // 2) draw to canvas
    const canvas = document.createElement('canvas')
    canvas.width = width
    canvas.height = height
    const ctx = canvas.getContext('2d')
    if (!ctx) throw new Error('Canvas 2D context not available')
    ctx.drawImage(bitmap, 0, 0, width, height)

    // 3) export blob
    const blob = await new Promise<Blob>((resolve, reject) => {
        canvas.toBlob(
            (b) => (b ? resolve(b) : reject(new Error('canvas.toBlob 失败'))),
            mimeType,
            quality,
        )
    })

    // 4) wrap as File(保留原文件名 + 后缀替换)
    const ext = mimeType === 'image/png' ? '.png' : mimeType === 'image/webp' ? '.webp' : '.jpg'
    const baseName = file.name.replace(/\.[^.]+$/, '')
    return new File([blob], `${baseName}${ext}`, {
        type: mimeType,
        lastModified: Date.now(),
    })
}

function loadBitmap(file: File): Promise<HTMLImageElement> {
    return new Promise((resolve, reject) => {
        const url = URL.createObjectURL(file)
        const img = new Image()
        img.onload = () => {
            URL.revokeObjectURL(url)
            resolve(img)
        }
        img.onerror = () => {
            URL.revokeObjectURL(url)
            reject(new Error('图片加载失败'))
        }
        img.src = url
    })
}

function scaleTo(w: number, h: number, max: number): { width: number; height: number } {
    if (w <= max && h <= max) return { width: w, height: h }
    const ratio = w > h ? max / w : max / h
    return { width: Math.round(w * ratio), height: Math.round(h * ratio) }
}
