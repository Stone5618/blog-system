<template>
  <div class="min-h-screen flex flex-col bg-gray-50 dark:bg-gray-950">
    <LayoutHeader />

    <main class="flex-1 pt-16">
      <slot />
    </main>

    <LayoutFooter />
  </div>
</template>

<script setup lang="ts">
import LayoutHeader from './Header.vue'
import LayoutFooter from './Footer.vue'
</script>
