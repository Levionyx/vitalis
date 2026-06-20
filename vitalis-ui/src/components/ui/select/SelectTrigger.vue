<script setup lang="ts">
import { computed } from 'vue'
import { SelectTrigger, type SelectTriggerProps } from 'reka-ui'
import { ChevronDown } from 'lucide-vue-next'
import { cn } from '@/lib/utils'

const props = defineProps<SelectTriggerProps & { class?: string; placeholder?: string }>()
const classes = computed(() =>
    cn(
        'flex h-10 w-full items-center justify-between rounded-md border border-input bg-background px-3 py-2 text-sm shadow-sm',
        'placeholder:text-muted-foreground',
        'focus:outline-none focus:ring-2 focus:ring-ring focus:ring-offset-1 focus:ring-offset-background',
        'disabled:cursor-not-allowed disabled:opacity-50 cursor-pointer',
        '[&>span]:line-clamp-1',
        props.class,
    ),
)
</script>

<template>
    <SelectTrigger v-bind="props" :class="classes">
        <slot />
        <ChevronDown class="size-4 opacity-50 shrink-0" />
    </SelectTrigger>
</template>
