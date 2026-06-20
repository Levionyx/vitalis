import { storeToRefs } from 'pinia'
import { useAppDataStore } from '@/stores/appData'

/**
 * 业务组件读取 appData 的语法糖 composable。
 * 返回与 storeToRefs 等价的 ref，模板里可直接用 appData.diseases（自动解包）。
 */
export function useAppData() {
    const store = useAppDataStore()
    return storeToRefs(store)
}
