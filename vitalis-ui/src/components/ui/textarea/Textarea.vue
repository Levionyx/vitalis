<script setup lang="ts">
import { computed } from 'vue'
import { cn } from '@/lib/utils'

const props = defineProps<{
    modelValue?: string
    class?: string
    placeholder?: string
    rows?: number
    disabled?: boolean
}>()

const emit = defineEmits<{
    (e: 'update:modelValue', v: string): void
}>()

const classes = computed(() =>
    cn(
        'flex min-h-[80px] w-full rounded-md border border-input bg-background px-3 py-2 text-sm shadow-sm',
        'placeholder:text-muted-foreground',
        'focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-ring focus-visible:ring-offset-1 focus-visible:ring-offset-background',
        'disabled:cursor-not-allowed disabled:opacity-50',
        props.class,
    ),
)
</script>

<template>
    <textarea
        :rows="rows ?? 3"
        :value="modelValue"
        :placeholder="placeholder"
        :disabled="disabled"
        :class="classes"
        @input="emit('update:modelValue', ($event.target as HTMLTextAreaElement).value)"
    />
</template>
