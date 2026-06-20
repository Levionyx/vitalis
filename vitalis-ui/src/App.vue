<script setup lang="ts">
import { Toaster } from 'vue-sonner'
import { RouterView } from 'vue-router'

import AppLayout from '@/layouts/AppLayout.vue'
import 'vue-sonner/style.css'
</script>

<template>
    <AppLayout>
        <RouterView v-slot="{ Component }">
            <transition name="fade" mode="out-in">
                <component :is="Component" />
            </transition>
        </RouterView>
    </AppLayout>
    <Toaster position="top-center" rich-colors :toast-options="{ duration: 2400 }" />
</template>

<style>
.fade-enter-active,
.fade-leave-active {
    transition: opacity 120ms ease;
}

.fade-enter-from,
.fade-leave-to {
    opacity: 0;
}
</style>
