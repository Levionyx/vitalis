import { differenceInCalendarDays, format, isToday, isYesterday, parseISO } from 'date-fns'

/** YYYY-MM-DD */
export const DATE_FMT = 'yyyy-MM-dd'
/** HH:mm */
export const TIME_FMT = 'HH:mm'

/** 统一格式化日期 */
export function fmtDate(d: Date | string): string {
    const date = typeof d === 'string' ? parseISO(d) : d
    return format(date, DATE_FMT)
}

/** 统一格式化时间 */
export function fmtTime(d: Date | string): string {
    const date = typeof d === 'string' ? parseISO(d) : d
    return format(date, TIME_FMT)
}

/** 友好的相对时间展示（如 "今天"、"昨天"、"3 天前"） */
export function relativeDate(d: Date | string): string {
    const date = typeof d === 'string' ? parseISO(d) : d
    if (isToday(date)) return '今天'
    if (isYesterday(date)) return '昨天'
    const diff = differenceInCalendarDays(new Date(), date)
    if (Math.abs(diff) < 7) return diff > 0 ? `${diff} 天前` : `${-diff} 天后`
    return format(date, 'M月d日')
}

/** 数字精度裁剪 */
export function round(value: number, digits = 2): number {
    const p = 10 ** digits
    return Math.round(value * p) / p
}
