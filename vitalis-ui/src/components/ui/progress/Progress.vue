<script setup lang="ts">
import { computed } from 'vue'
import { cn } from '@/lib/utils'

const props = defineProps<{ modelValue?: number; class?: string }>()

const value = computed(() => {
    const v = props.modelValue ?? 0
    return Math.max(0, Math.min(100, v))
})
</script>

<template>
    <div
        :class="cn('relative h-2 w-full overflow-hidden rounded-full bg-secondary', props.class)"
        role="progressbar"
        :aria-valuenow="value"
        aria-valuemin="0"
        aria-valuemax="100"
    >
        <div class="h-full bg-primary transition-all" :style="{ width: `${value}%` }" />
    </div>
</template>
