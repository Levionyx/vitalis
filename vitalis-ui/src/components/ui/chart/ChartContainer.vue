<script setup lang="ts">
import { computed } from 'vue'
import { cn } from '@/lib/utils'

const props = defineProps<{ class?: string; height?: number }>()
const style = computed(() => ({ height: `${props.height ?? 240}px` }))
const classes = computed(() => cn('w-full', props.class))
</script>

<template>
    <div :class="classes" :style="style">
        <slot />
    </div>
</template>
