<script setup lang="ts">
import { ref } from 'vue'
import CodeEditorView from '@/views/editor/codeEditor/CodeEditorView.vue'
import DiagramEditorView from '@/views/editor/diagramEditor/DiagramEditorView.vue'
import { codeEditorSolve } from '@/views/editor/codeEditor/CodeEditorSolve'
import { menuSolve } from '@/views/menu/MenuSolve'

// 调用codeEditor中实现的formatter功能
const codeEditorStore = codeEditorSolve();
const menuStore = menuSolve();

// 当前选中的编辑器类型
const activeEditor = ref<'code' | 'diagram'>('code')

// 标签切换处理
const switchEditor = (type: 'code' | 'diagram') => {
  activeEditor.value = type
}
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
          title="Format"
          class="format-button"
          @click="codeEditorStore.formatDocument"
        >
          <svg class="format-icon" viewBox="0 0 24 24" fill="none">
            <path d="M4 7h16M4 12h12M4 17h8"
                  stroke="currentColor"
                  stroke-width="2"
                  stroke-linecap="round"
                  stroke-linejoin="round"/>
            <path d="M19 5l-4 4m4-4l-4-4"
                  stroke="currentColor"
                  stroke-width="1.5"
                  stroke-linecap="round"
                  transform="translate(0 14)"/>
          </svg>
        </button>
        <button
            v-if="activeEditor === 'code'"
            class="compile-button"
            @click="menuStore.compileModel"
        >
          Compile Model
        </button>
      </div>
    </div>

    <!-- 编辑器内容区域 -->
    <div class="editor-content">
      <CodeEditorView v-show="activeEditor === 'code'" />
      <DiagramEditorView v-show="activeEditor === 'diagram'" />
    </div>
  </div>
</template>

<style scoped>
.editor-container {
  width: 100%; /* 确保容器宽度随父元素变化 */
  height: 100%;
  display: flex;
  flex-direction: column;
}

.top-bar {
  width: 100%; /* 宽度随容器变化 */
  height: 32px;
  padding: 0 12px;
  background-color: var(--topbar-background-grey-1);
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 20px;
  overflow: hidden; /* 防止内容溢出 */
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
  color: var(--button-background-green-3);
  background-color: var(--button-background-grey-2);
}

.tab-button.active {
  color: var(--button-background-green-3);
  background-color: var(--button-background-grey-2);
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
  background: none;
  border: none;
  cursor: pointer;
  width: 31px;
  height: 31px;
  padding: 6px;
  margin: 0; /* 调整边距 */
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 4px;
}

.format-button:hover {
  background-color: var(--button-background-grey-2); /* 鼠标悬停时的背景颜色 */
}

.format-icon {
  width: 18px;
  height: 18px;
  color: var(--button-icon-white); /* 确保图标是浅色的 */
}

.compile-button {
  height: 28px;
  padding: 0 16px;
  border: none;
  font-weight: bold;
  font-size: 14px;
  border-radius: 4px;
  background-color: var(--button-background-green-1);
  color: white;
  cursor: pointer;
  transition: background-color 0.2s ease;
}

.compile-button:hover {
  background-color: var(--button-background-green-2);
}

.editor-content {
  flex: 1;
  position: relative;
  overflow: hidden;
}


</style>