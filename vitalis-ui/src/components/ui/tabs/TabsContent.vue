<script setup lang="ts">
import { computed } from 'vue'
import { TabsContent, type TabsContentProps } from 'reka-ui'
import { cn } from '@/lib/utils'

const props = defineProps<TabsContentProps & { class?: string }>()
const classes = computed(() =>
    cn('mt-2 ring-offset-background focus-visible:outline-none', props.class),
)
</script>

<template>
    <TabsContent v-bind="props" :class="classes">
        <slot />
    </TabsContent>
</template>
