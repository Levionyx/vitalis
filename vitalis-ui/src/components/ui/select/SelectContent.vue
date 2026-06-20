<script setup lang="ts">
import { computed } from 'vue'
import {
    SelectContent,
    type SelectContentEmits,
    type SelectContentProps,
    SelectPortal,
    SelectViewport,
    useForwardPropsEmits,
} from 'reka-ui'
import { cn } from '@/lib/utils'

interface Props extends SelectContentProps {
    class?: string
}

interface Emits extends SelectContentEmits {}

const props = defineProps<Props>()
const emits = defineEmits<Emits>()

const delegated = computed(() => {
    const { class: _, ...rest } = props
    return rest
})

const forwarded = useForwardPropsEmits(delegated, emits)
</script>

<template>
    <SelectPortal>
        <SelectContent
            v-bind="forwarded"
            :class="
                cn(
                    'relative z-50 max-h-96 min-w-32 overflow-hidden rounded-md border bg-popover text-popover-foreground shadow-md reka-content',
                    'data-[side=bottom]:translate-y-1 data-[side=left]:-translate-x-1 data-[side=right]:translate-x-1 data-[side=top]:-translate-y-1',
                    props.class,
                )
            "
            position="popper"
        >
            <SelectViewport class="p-1">
                <slot />
            </SelectViewport>
        </SelectContent>
    </SelectPortal>
</template>
