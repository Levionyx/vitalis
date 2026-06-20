<script setup lang="ts">
import { computed } from 'vue'
import { AlertDialogTitle, type AlertDialogTitleProps } from 'reka-ui'
import { cn } from '@/lib/utils'

const props = defineProps<AlertDialogTitleProps & { class?: string }>()
const classes = computed(() => cn('text-lg font-semibold', props.class))
</script>

<template>
    <AlertDialogTitle v-bind="props" :class="classes">
        <slot />
    </AlertDialogTitle>
</template>
