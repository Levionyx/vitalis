<script setup lang="ts">
import { computed } from 'vue'
import { Check, Minus } from 'lucide-vue-next'
import { cn } from '@/lib/utils'

const props = defineProps<{
    modelValue?: boolean | 'indeterminate'
    class?: string
    disabled?: boolean
    id?: string
}>()

const emit = defineEmits<{
    (e: 'update:modelValue', v: boolean): void
}>()

const checked = computed(() => props.modelValue === true)
const indeterminate = computed(() => props.modelValue === 'indeterminate')

function toggle(): void {
    if (props.disabled) return
    emit('update:modelValue', !checked.value)
}
</script>

<template>
    <button
        type="button"
        role="checkbox"
        :id="id"
        :aria-checked="indeterminate ? 'mixed' : checked"
        :disabled="disabled"
        :class="
            cn(
                'peer size-5 shrink-0 rounded-md border-2 border-primary/40 bg-background transition-colors cursor-pointer',
                'hover:border-primary',
                'focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-ring focus-visible:ring-offset-1 focus-visible:ring-offset-background',
                'disabled:cursor-not-allowed disabled:opacity-50',
                (checked || indeterminate) && 'bg-primary border-primary text-primary-foreground',
                props.class,
            )
        "
        @click="toggle"
    >
        <Check v-if="checked" class="size-3.5 stroke-[3]" />
        <Minus v-else-if="indeterminate" class="size-3.5 stroke-[3]" />
    </button>
</template>
