<script setup lang="ts">
defineProps<{ msg: string }>()
</script>

<template>
  <div>
    <h1>{{ msg }}</h1>
    <p>这是关于页面。</p>
  </div>
</template>
