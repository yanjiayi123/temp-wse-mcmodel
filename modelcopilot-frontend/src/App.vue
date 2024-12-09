<script setup lang="ts">
import TreeView from './components/TreeView.vue'
import CodeEditor from './components/CodeEditor.vue'
import GraphDisplay from './components/GraphDisplay.vue'
import { ref, watch, onMounted } from 'vue'
import { useEditorStore } from './stores/editor'
import { useFileSystemStore } from './stores/fileSystem'

const codeEditor = ref<InstanceType<typeof CodeEditor> | null>(null)
const editorStore = useEditorStore()
const fileSystemStore = useFileSystemStore()

// 监听 store 中的 content 变化
watch(() => editorStore.currentContent, (newContent) => {
  console.log('检测到content变化:', newContent)
  if (codeEditor.value) {
    codeEditor.value.setContent(newContent)
    console.log('已更新编辑器内容')
  }
})

// 在组件挂载时清理状态
onMounted(() => {
  fileSystemStore.clearFiles()
  editorStore.setContent('')
  editorStore.setFilePath('')
  editorStore.setStructurePath('')
})
</script>

<template>
  <div class="main-container">
    <div class="tree-view">
      <TreeView />
    </div>
    <div class="code-editor">
      <CodeEditor ref="codeEditor" />
    </div>
    <div class="graph-display">
      <GraphDisplay />
    </div>
  </div>
</template>

<style>
:root {
  --primary-color: #3498db;
  --secondary-color: #2ecc71;
  --background-color: #ecf0f1;
  --text-color: #34495e;
  --border-color: #bdc3c7;
}

body {
  font-family: 'Roboto', sans-serif;
  background-color: var(--background-color);
  color: var(--text-color);
}

.main-container {
  display: flex;
  min-height: 100vh;
  width: 100%;
}

.tree-view > div, .code-editor, .graph-display {
  padding: 20px;
}

.code-editor, .graph-display {
  box-shadow: 0 0 10px rgba(0, 0, 0, 0.1);
}

.tree-view {
  flex: 1;
  background-color: #f8f9fa;
}

.code-editor {
  flex: 2;
  border-right: 1px solid var(--border-color);
  background-color: #ffffff;
}

.graph-display {
  flex: 1;
  background-color: #ffffff;
}
</style>
