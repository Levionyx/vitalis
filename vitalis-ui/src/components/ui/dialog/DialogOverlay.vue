<script setup lang="ts">
import { computed } from 'vue'
import { DialogOverlay, type DialogOverlayProps } from 'reka-ui'
import { cn } from '@/lib/utils'

const props = defineProps<DialogOverlayProps & { class?: string }>()
const classes = computed(() =>
    cn('fixed inset-0 z-50 bg-black/50 backdrop-blur-sm reka-overlay', props.class),
)
</script>

<template>
    <DialogOverlay v-bind="props" :class="classes" />
</template>
