<script setup lang="ts">
import { computed, useAttrs } from 'vue'
import { cn } from '@/lib/utils'

defineOptions({ inheritAttrs: false })

const props = defineProps<{
    modelValue?: string | number
    type?: string
    class?: string
    placeholder?: string
    disabled?: boolean
    required?: boolean
    id?: string
}>()

const emit = defineEmits<{
    (e: 'update:modelValue', v: string | number): void
    (e: 'blur', ev: FocusEvent): void
    (e: 'focus', ev: FocusEvent): void
}>()

const attrs = useAttrs()

const classes = computed(() =>
    cn(
        'flex h-10 w-full rounded-md border border-input bg-background px-3 py-2 text-sm shadow-sm transition-colors',
        'placeholder:text-muted-foreground',
        'focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-ring focus-visible:ring-offset-1 focus-visible:ring-offset-background',
        'disabled:cursor-not-allowed disabled:opacity-50',
        props.class,
    ),
)
</script>

<template>
    <input
        :id="id"
        :type="type ?? 'text'"
        :value="modelValue"
        :placeholder="placeholder"
        :disabled="disabled"
        :required="required"
        :class="classes"
        v-bind="attrs"
        @input="emit('update:modelValue', ($event.target as HTMLInputElement).value)"
        @blur="emit('blur', $event)"
        @focus="emit('focus', $event)"
    />
</template>
