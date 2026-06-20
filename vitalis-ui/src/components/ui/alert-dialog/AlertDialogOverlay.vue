<script setup lang="ts">
import { computed } from 'vue'
import { AlertDialogOverlay, type AlertDialogOverlayProps } from 'reka-ui'
import { cn } from '@/lib/utils'

const props = defineProps<AlertDialogOverlayProps & { class?: string }>()
const classes = computed(() =>
    cn('fixed inset-0 z-50 bg-black/50 backdrop-blur-sm reka-overlay', props.class),
)
</script>

<template>
    <AlertDialogOverlay v-bind="props" :class="classes" />
</template>
