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
  --tree-width: 20%;      /* 左侧树图宽度 */
  --editor-width: 55%;    /* 中间编辑器宽度 */
  --graph-width: 25%;     /* 右侧图形宽度 */
}

body {
  margin: 0;
  padding: 0;
  font-family: 'Roboto', sans-serif;
  background-color: var(--background-color);
  color: var(--text-color);
  overflow: hidden;
}

.main-container {
  display: grid;
  grid-template-columns: var(--tree-width) var(--editor-width) var(--graph-width);
  grid-template-areas: "tree editor graph";
  width: 100vw;
  height: 100vh;
  overflow: hidden;
}

.tree-view {
  grid-area: tree;
  overflow-y: auto;
  border-right: 1px solid var(--border-color);
}

.code-editor {
  grid-area: editor;
  overflow: hidden;
  display: flex;
  flex-direction: column;
}

.graph-display {
  grid-area: graph;
  overflow-y: auto;
  border-left: 1px solid var(--border-color);
}
</style>
