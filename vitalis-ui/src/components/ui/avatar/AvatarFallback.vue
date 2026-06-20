<script setup lang="ts">
import { computed } from 'vue'
import { cn } from '@/lib/utils'

const props = defineProps<{ class?: string; text?: string }>()

const display = computed(() => {
    if (!props.text) return '?'
    return props.text.slice(0, 1).toUpperCase()
})
</script>

<template>
    <div
        :class="
            cn(
                'flex h-full w-full items-center justify-center rounded-full bg-primary/15 text-primary font-semibold',
                props.class,
            )
        "
    >
        <slot>{{ display }}</slot>
    </div>
</template>
