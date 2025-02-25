<script setup lang="ts">
import { ref } from 'vue'
import CodeEditorView from '@/views/editor/codeEditor/CodeEditorView.vue'
import DiagramEditorView from '@/views/editor/diagramEditor/DiagramEditorView.vue'

// 当前选中的编辑器类型
const activeEditor = ref<'code' | 'diagram'>('code')

// 标签切换处理
const switchEditor = (type: 'code' | 'diagram') => {
  activeEditor.value = type
}

const codeEditorRef = ref<InstanceType<typeof CodeEditorView>>();

const handleFormat = () => {
  codeEditorRef.value?.formatDocument();
};
</script>

<template>
  <div class="editor-container">
    <!-- 顶部栏 -->
    <div class="top-bar">
      <div class="tabs">
        <button
          class="tab-button"
          :class="{ active: activeEditor === 'code' }"
          @click="switchEditor('code')"
        >
          Code Editor
        </button>
        <button
          class="tab-button"
          :class="{ active: activeEditor === 'diagram' }"
          @click="switchEditor('diagram')"
        >
          Diagram Editor
        </button>
      </div>

      <!-- 右侧不同按钮 -->
      <div class="right-controls">
        <button
          v-if="activeEditor === 'code'"
          class="format-button"
          @click="handleFormat"
        >
          Format
        </button>
      </div>
    </div>

    <!-- 编辑器内容区域 -->
    <div class="editor-content">
      <CodeEditorView
        v-show="activeEditor === 'code'"
        ref="codeEditorRef"
      />
      <DiagramEditorView v-show="activeEditor === 'diagram'" />
    </div>
  </div>
</template>

<style scoped>
.editor-container {
  /* 根据内容扩展宽度 */
  min-width: max-content;
  height: 100%;
  display: flex;
  flex-direction: column;
}

.top-bar {
  width: 100%;
  /* 根据内容扩展宽度 */
  min-width: max-content;
  height: 32px;
  padding: 0 12px;
  background-color: var(--topbar-background-grey-1);
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 20px;
}

.tabs {
  display: flex;
  gap: 8px;
}

.tab-button {
  height: 28px;
  padding: 0 16px;
  border: none;
  background: none;
  color: var(--topbar-text-white);
  cursor: pointer;
  position: relative;
  font-weight: bold;
  transition: all 0.2s ease;
}

.tab-button:hover {
  color: var(--button-background-green-1);
}

.tab-button.active {
  color: var(--button-background-green-1);
}

.tab-button.active::after {
  content: '';
  position: absolute;
  bottom: -4px;
  left: 0;
  right: 0;
  height: 2px;
  background-color: var(--button-background-green-1);
}

.right-controls {
  display: flex;
  gap: 8px;
  align-items: center;
}

.format-button {
  height: 28px;
  padding: 0 16px;
  border: none;
  font-weight: bold;
  font-size: 12px;
  border-radius: 4px;
  background-color: var(--button-background-green-1);
  color: white;
  cursor: pointer;
  transition: background-color 0.2s ease;
}

.format-button:hover {
  background-color: var(--button-background-green-2);
}

.editor-content {
  flex: 1;
  position: relative;
  overflow: hidden;
}


</style>