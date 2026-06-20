import type { AppData, Disease, HealthIndicator, Medication } from './types'

/**
 * 生成唯一 ID。前缀用于在不同实体间肉眼可分辨。
 */
export function newId(prefix: string): string {
    return `${prefix}-${Date.now()}-${Math.random().toString(36).slice(2, 8)}`
}

/**
 * 首次启动时写入的"乙肝"模板数据。
 *
 * ID 写死以便和文档示例对齐；createdAt 使用当前时间，保证 reset 后时间合理。
 */
export function createInitialAppData(): AppData {
    const now = new Date().toISOString()

    const hbv: Disease = {
        id: 'disease-hbv',
        name: '乙型肝炎',
        description: '慢性乙型病毒性肝炎 (CHB)',
        createdAt: now,
    }

    const medications: Medication[] = [
        {
            id: 'med-entecavir',
            diseaseId: hbv.id,
            name: '恩替卡韦',
            dosage: '0.5mg',
            frequency: '每日一次',
            reminderTime: '08:00',
            stock: 30,
            stockWarningLevel: 7,
            isActive: true,
            createdAt: now,
        },
        {
            id: 'med-tenofovir',
            diseaseId: hbv.id,
            name: '替诺福韦',
            dosage: '300mg',
            frequency: '每日一次',
            reminderTime: '08:00',
            stock: 30,
            stockWarningLevel: 7,
            isActive: false,
            createdAt: now,
        },
        {
            id: 'med-taf',
            diseaseId: hbv.id,
            name: '丙酚替诺福韦',
            dosage: '25mg',
            frequency: '每日一次',
            reminderTime: '08:00',
            stock: 30,
            stockWarningLevel: 7,
            isActive: false,
            createdAt: now,
        },
    ]

    const indicators: HealthIndicator[] = [
        {
            id: 'ind-hbv-dna',
            diseaseId: hbv.id,
            name: 'HBV-DNA',
            unit: 'IU/mL',
            description: '乙肝病毒载量',
        },
        {
            id: 'ind-hbsag',
            diseaseId: hbv.id,
            name: 'HBsAg',
            unit: 'IU/mL',
            description: '乙肝表面抗原定量',
        },
        {
            id: 'ind-hbeag',
            diseaseId: hbv.id,
            name: 'HBeAg',
            unit: 'S/CO',
            description: '乙肝e抗原',
        },
        {
            id: 'ind-alt',
            diseaseId: hbv.id,
            name: 'ALT',
            unit: 'U/L',
            normalMin: 0,
            normalMax: 40,
            description: '谷丙转氨酶',
        },
        {
            id: 'ind-ast',
            diseaseId: hbv.id,
            name: 'AST',
            unit: 'U/L',
            normalMin: 0,
            normalMax: 40,
            description: '谷草转氨酶',
        },
        {
            id: 'ind-plt',
            diseaseId: hbv.id,
            name: 'PLT',
            unit: '10^9/L',
            normalMin: 125,
            normalMax: 350,
            description: '血小板计数',
        },
        {
            id: 'ind-tbil',
            diseaseId: hbv.id,
            name: 'TBIL',
            unit: 'umol/L',
            normalMin: 0,
            normalMax: 21,
            description: '总胆红素',
        },
        {
            id: 'ind-afp',
            diseaseId: hbv.id,
            name: 'AFP',
            unit: 'ng/mL',
            normalMin: 0,
            normalMax: 7,
            description: '甲胎蛋白',
        },
    ]

    return {
        userProfile: undefined,
        diseases: [hbv],
        medications,
        medicationLogs: [],
        healthIndicators: indicators,
        healthRecords: [],
        appointments: [],
        initialized: true,
    }
}
