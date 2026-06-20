<script setup lang="ts">
defineProps<{ src?: string; alt?: string }>()
</script>

<template>
    <img
        v-if="src"
        :src="src"
        :alt="alt"
        class="aspect-square h-full w-full object-cover"
        referrerpolicy="no-referrer"
    />
</template>
