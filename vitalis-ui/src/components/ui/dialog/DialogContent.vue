<script setup lang="ts">
import { computed } from 'vue'
import {
    DialogContent,
    type DialogContentEmits,
    type DialogContentProps,
    DialogClose,
    useForwardPropsEmits,
} from 'reka-ui'
import { X } from 'lucide-vue-next'
import { cn } from '@/lib/utils'

interface Props extends DialogContentProps {
    class?: string
    showClose?: boolean
}

interface Emits extends DialogContentEmits {}

const props = withDefaults(defineProps<Props>(), {
    showClose: true,
})
const emits = defineEmits<Emits>()

const delegatedProps = computed(() => {
    const { class: _, showClose: __, ...delegated } = props
    return delegated
})

const forwarded = useForwardPropsEmits(delegatedProps, emits)
</script>

<template>
    <DialogPortal>
        <DialogOverlay />
        <DialogContent
            v-bind="forwarded"
            :class="
                cn(
                    'fixed left-1/2 top-1/2 z-50 grid w-full max-w-lg -translate-x-1/2 -translate-y-1/2 gap-4 border bg-background p-6 shadow-lg sm:rounded-lg reka-content',
                    'max-h-[85vh] overflow-y-auto',
                    props.class,
                )
            "
        >
            <slot />

            <DialogClose
                v-if="showClose"
                class="absolute right-4 top-4 rounded-sm opacity-70 ring-offset-background transition-opacity hover:opacity-100 focus:outline-none focus:ring-2 focus:ring-ring focus:ring-offset-2 cursor-pointer"
            >
                <X class="size-4" />
                <span class="sr-only">关闭</span>
            </DialogClose>
        </DialogContent>
    </DialogPortal>
</template>
