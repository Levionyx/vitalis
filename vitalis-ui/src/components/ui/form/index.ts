/**
 * 表单工具集。
 *
 * shadcn-vue 风格下，FormField / FormItem / FormControl / FormMessage 通常由
 * 自动生成的 Form 包提供；这里直接复用 vee-validate + zod 的 Field / ErrorMessage，
 * 并暴露一些常用轻量包装组件，保持模板代码整齐。
 */
export { Field as FormField, ErrorMessage as FormMessage } from 'vee-validate'
export { default as FormItem } from './FormItem.vue'
export { default as FormLabel } from './FormLabel.vue'
export { default as FormDescription } from './FormDescription.vue'
export { default as FormControl } from './FormControl.vue'
