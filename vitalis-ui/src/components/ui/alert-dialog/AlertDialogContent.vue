<script setup lang="ts">
import { computed } from 'vue'
import {
    AlertDialogContent,
    type AlertDialogContentEmits,
    type AlertDialogContentProps,
    useForwardPropsEmits,
} from 'reka-ui'
import { cn } from '@/lib/utils'

interface Props extends AlertDialogContentProps {
    class?: string
}

interface Emits extends AlertDialogContentEmits {}

const props = defineProps<Props>()
const emits = defineEmits<Emits>()

const delegated = computed(() => {
    const { class: _, ...rest } = props
    return rest
})

const forwarded = useForwardPropsEmits(delegated, emits)
</script>

<template>
    <AlertDialogPortal>
        <AlertDialogOverlay />
        <AlertDialogContent
            v-bind="forwarded"
            :class="
                cn(
                    'fixed left-1/2 top-1/2 z-50 grid w-full max-w-lg -translate-x-1/2 -translate-y-1/2 gap-4 border bg-background p-6 shadow-lg sm:rounded-lg reka-content',
                    props.class,
                )
            "
        >
            <slot />
        </AlertDialogContent>
    </AlertDialogPortal>
</template>
