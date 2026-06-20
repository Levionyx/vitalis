<script setup lang="ts">
import { computed } from 'vue'
import { AlertDialogDescription, type AlertDialogDescriptionProps } from 'reka-ui'
import { cn } from '@/lib/utils'

const props = defineProps<AlertDialogDescriptionProps & { class?: string }>()
const classes = computed(() => cn('text-sm text-muted-foreground', props.class))
</script>

<template>
    <AlertDialogDescription v-bind="props" :class="classes">
        <slot />
    </AlertDialogDescription>
</template>
