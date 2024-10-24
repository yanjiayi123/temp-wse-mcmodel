<script setup lang="ts">
defineProps<{ msg: string }>()
</script>

<template>
  <div>
    <h1>{{ msg }}</h1>
    <p>欢迎来到首页!</p>
  </div>
</template>
