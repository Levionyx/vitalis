<script setup lang="ts">
import { computed } from 'vue'
import { cn } from '@/lib/utils'

const props = defineProps<{ class?: string; size?: 'sm' | 'md' | 'lg' }>()

const sizeClass = computed(() => {
    switch (props.size) {
        case 'sm':
            return 'size-8'
        case 'lg':
            return 'size-16'
        default:
            return 'size-12'
    }
})
</script>

<template>
    <div
        :class="
            cn(
                'relative flex shrink-0 overflow-hidden rounded-full bg-muted items-center justify-center',
                sizeClass,
                props.class,
            )
        "
    >
        <slot />
    </div>
</template>
