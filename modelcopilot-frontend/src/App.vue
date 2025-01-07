<script setup lang="ts">
import TreeView from './components/TreeView.vue'
import CodeEditor from './components/CodeEditor.vue'
import GraphDisplay from './components/GraphDisplay.vue'
import MenuBar from './components/MenuBar.vue'
import { ref, watch, onMounted, onUnmounted } from 'vue'
import { useEditorStore } from './stores/editor'
import { useFileSystemStore } from './stores/fileSystem'

const codeEditor = ref<InstanceType<typeof CodeEditor> | null>(null)
const editorStore = useEditorStore()
const fileSystemStore = useFileSystemStore()

// 添加宽度状态
const treeWidth = ref(window.innerWidth * 0.2)
const editorWidth = ref(window.innerWidth * 0.55)
const graphWidth = ref(window.innerWidth * 0.25)
const isCollapsed = ref(false) // 是否收缩
const showCollapseIcon = ref(false) // 是否显示缩放图标

// 调整大小相关状态
const isResizing = ref(false)
const currentResizeTarget = ref<'tree' | 'editor' | null>(null)
const startX = ref(0)
const startWidths = ref({
  tree: 0,
  editor: 0,
  graph: 0
})

// 开始调整大小
const startResize = (target: 'tree' | 'editor') => {
  isResizing.value = true
  currentResizeTarget.value = target
  startX.value = window.event?.clientX || 0
  startWidths.value = {
    tree: treeWidth.value,
    editor: editorWidth.value,
    graph: graphWidth.value
  }

  document.addEventListener('mousemove', handleMouseMove)
  document.addEventListener('mouseup', stopResize)
}

// 处理鼠标移动
const handleMouseMove = (e: MouseEvent) => {
  if (!isResizing.value) return

  const dx = e.clientX - startX.value
  const totalWidth = window.innerWidth

  if (currentResizeTarget.value === 'tree') {
    let newTreeWidth = startWidths.value.tree + dx
    let newEditorWidth = startWidths.value.editor - dx

    // 添加最小宽度限制
    if (newTreeWidth >= 150 && newEditorWidth >= 300) {
      treeWidth.value = newTreeWidth
      editorWidth.value = newEditorWidth
    }
  } else if (currentResizeTarget.value === 'editor') {
    let newEditorWidth = startWidths.value.editor + dx
    let newGraphWidth = startWidths.value.graph - dx

    // 添加最小宽度限制
    if (newEditorWidth >= 300 && newGraphWidth >= 200) {
      editorWidth.value = newEditorWidth
      graphWidth.value = newGraphWidth
    }
  }
}

// 停止调整大小
const stopResize = () => {
  isResizing.value = false
  currentResizeTarget.value = null
  document.removeEventListener('mousemove', handleMouseMove)
  document.removeEventListener('mouseup', stopResize)
}

// 监听窗口大小变化
const handleResize = () => {
  const totalWidth = window.innerWidth
  const ratio = {
    tree: treeWidth.value / totalWidth,
    editor: editorWidth.value / totalWidth,
    graph: graphWidth.value / totalWidth
  }

  treeWidth.value = totalWidth * ratio.tree
  editorWidth.value = totalWidth * ratio.editor
  graphWidth.value = totalWidth * ratio.graph
}

// 切换收缩状态
const toggleCollapse = () => {
  isCollapsed.value = !isCollapsed.value
  if (isCollapsed.value) {
    editorWidth.value = window.innerWidth - treeWidth.value
  } else {
    editorWidth.value = window.innerWidth - treeWidth.value - graphWidth.value
  }
  console.log(editorWidth.value)
}

onMounted(() => {
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
})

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
  <div class="app-container">
    <MenuBar />
    <div class="main-container">
      <div class="tree-view" :style="{ width: treeWidth + 'px' }">
        <TreeView />
      </div>
      <div class="resize-handle" @mousedown="startResize('tree')"></div>
      <div class="code-editor" :style="{ width: editorWidth + 'px' }">
        <CodeEditor ref="codeEditor" />
      </div>
      <div class="resize-handle" @mousedown="startResize('editor')"></div>
<!--      <div class="graph-display" :style="{ width: graphWidth + 'px' }">-->
<!--        <GraphDisplay />-->
      <div class="graph-display" :style="{ width: isCollapsed ? '0' : graphWidth + 'px' }">
        <GraphDisplay :isCollapsed="isCollapsed" @toggleCollapse="toggleCollapse" />
      </div>
      <!-- 缩放按钮 -->
      <div class="collapse-handle" :style="{ left: isCollapsed ? 'calc(100% - 20px)' : 'calc(100% - ' + (graphWidth + 20) + 'px)' }" @mouseover="showCollapseIcon = true" @mouseleave="showCollapseIcon = false">
        <div class="collapse-icon" v-if="showCollapseIcon" @click="toggleCollapse">
          {{ !isCollapsed ? '➡️' : '⬅️' }}
        </div>
      </div>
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
  --resize-handle-width: 5px; /* 调整手柄宽度 */
}

body {
  margin: 0;
  padding: 0;
  font-family: 'Roboto', sans-serif;
  background-color: var(--background-color);
  color: var(--text-color);
  overflow: hidden;
}

.app-container {
  display: flex;
  flex-direction: column;
  height: 100vh;
  overflow: hidden;
}

.main-container {
  display: flex;
  width: 100vw;
  height: 100vh;
  overflow: hidden;
}

.tree-view {
  width: var(--tree-width);
  min-width: 150px;
  overflow-y: auto;
  position: relative;
}

.code-editor {
  width: var(--editor-width);
  min-width: 300px;
  overflow: hidden;
  display: flex;
  flex-direction: column;
  position: relative;
}

.graph-display {
  width: var(--graph-width);
  min-width: 200px;
  overflow: hidden; /* 隐藏溢出内容 */
  /*overflow-y: auto;*/
  position: relative;
  transition: width 0.3s ease;
}

.resize-handle {
  width: var(--resize-handle-width);
  background-color: var(--border-color);
  cursor: col-resize;
  transition: background-color 0.2s;
}

.resize-handle:hover {
  background-color: var(--primary-color);
}

.collapse-handle {
  position: absolute;
  top: 0;
  height: 100%;
  width: 20px;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  z-index: 10;
  transition: left 0.3s ease;
}

.collapse-icon {
  background-color: #ddd;
  padding: 10px;
  border-radius: 50%;
  box-shadow: 0 2px 5px rgba(0, 0, 0, 0.2);
  font-size: 16px;
  color: #333;
}
</style>
