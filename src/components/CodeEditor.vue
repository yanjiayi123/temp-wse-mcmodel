<template>
  <div class="code-editor-container">
    <textarea v-model="code" placeholder="在这里编写代码"></textarea>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'

const code = ref('')
</script>

<style scoped>
.code-editor-container {
  height: 100%;
}

textarea {
  width: 100%;
  height: 100%;
  border: none;
  resize: none;
  font-family: 'Fira Code', monospace;
  font-size: 14px;
  line-height: 1.5;
  padding: 10px;
  background-color: #282c34;
  color: #abb2bf;
}
</style>
