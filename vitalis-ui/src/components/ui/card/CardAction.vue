<script setup lang="ts">
import { computed } from 'vue'
import { cn } from '@/lib/utils'

const props = defineProps<{ class?: string }>()
const classes = computed(() => cn('absolute right-4 top-4', props.class))
</script>

<template>
    <div :class="classes">
        <slot />
    </div>
</template>
