<script setup lang="ts">
import { computed } from 'vue'
import { cn } from '@/lib/utils'

const props = defineProps<{
    modelValue?: boolean
    class?: string
    disabled?: boolean
    id?: string
}>()

const emit = defineEmits<{
    (e: 'update:modelValue', v: boolean): void
}>()

const on = computed(() => !!props.modelValue)
</script>

<template>
    <button
        type="button"
        role="switch"
        :id="id"
        :aria-checked="on"
        :disabled="disabled"
        :class="
            cn(
                'peer inline-flex h-6 w-11 shrink-0 cursor-pointer items-center rounded-full border-2 border-transparent transition-colors',
                'focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-ring focus-visible:ring-offset-2 focus-visible:ring-offset-background',
                'disabled:cursor-not-allowed disabled:opacity-50',
                on ? 'bg-primary' : 'bg-input',
                props.class,
            )
        "
        @click="!disabled && emit('update:modelValue', !on)"
    >
        <span
            :class="
                cn(
                    'pointer-events-none block size-5 rounded-full bg-background shadow-lg ring-0 transition-transform',
                    on ? 'translate-x-5' : 'translate-x-0',
                )
            "
        />
    </button>
</template>
