<template>
  <div class="editor-container">
    <div ref="editorEl" class="editor"></div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue';
import { codeEditorSolve } from '@/views/editor/codeEditor/CodeEditorSolve'

const editorEl = ref<HTMLElement>();
const codeEditorStore = codeEditorSolve();

onMounted(() => {

  // 初始化编辑器
  if (editorEl.value) {
    codeEditorStore.initializeEditor(editorEl.value);
  }

});
</script>

<style scoped>
.editor-container {
  height: 100vh;
  border: 1px solid #333;
}

.editor {
  width: 100%;
  height: 100%;
}
</style>