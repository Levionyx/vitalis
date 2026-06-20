<script setup lang="ts">
import { computed } from 'vue'
import { cn } from '@/lib/utils'

const props = defineProps<{ class?: string; orientation?: 'horizontal' | 'vertical' }>()
const classes = computed(() =>
    cn(
        'shrink-0 bg-border',
        props.orientation === 'vertical' ? 'w-px h-full' : 'h-px w-full',
        props.class,
    ),
)
</script>

<template>
    <div :class="classes" role="separator" />
</template>
