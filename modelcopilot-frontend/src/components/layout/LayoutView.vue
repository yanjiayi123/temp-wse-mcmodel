<script setup lang="ts">
import MenuView from '@/views/menu/MenuView.vue'
import TreeView from '@/views/tree/TreeView.vue'
import EditorView from '@/views/editor/EditorView.vue'
import OutputView from '@/views/output/OutputView.vue'
import DiagramView from '@/views/diagram/DiagramView.vue'
import { layoutSolve } from '@/components/layout/LayoutSolve'

const layout = layoutSolve()

// 计算可用高度（总高度减去菜单栏）
const mainHeight = `calc(100vh - ${layout.menuHeight}px)`
</script>

<template>
  <div class="app-container">
    <!-- 菜单栏 -->
    <div class="view-container" :style="{ height: layout.menuHeight + 'px' }">
      <MenuView />
    </div>
    <!-- 出去菜单栏的主要区域 -->
    <div class="main-container" :style="{ height: mainHeight }">
      <!-- 左侧树形面板 -->
      <div class="view-container" :style="{ width: `${layout.treeWidth}vw` }">
        <TreeView />
      </div>
      <!-- 树图右侧拖动条(收缩状态触发disabled禁止高亮) -->
      <div class="drag-handle horizontal" :class="{ disabled: (layout.treeWidth == 0||layout.ediOutWidth == 0) }"
           @mousedown="layout.startDrag($event, 'tree')">
        <button v-if="layout.ediOutWidth > 0" class="collapse-button" @click="layout.treeLarger()" :style="{ transform: 'translateX(50%)' }">
          {{ '▶' }}
        </button>
        <button class="collapse-button" @click="layout.treeSmaller()" :style="{ transform: 'translateX(-50%)' }">
          {{ '◀' }}
        </button>
      </div>
      <!-- 中间代码输出区域 -->
      <div class="editor-output-container" :style="{ width: `${layout.ediOutWidth}vw` }">
        <div class="view-container" :style="{ height: `${layout.editorHeight}%` }">
          <EditorView />
        </div>

        <!-- 输出区拖动条(收缩状态触发disabled禁止高亮) -->
        <div v-if="layout.ediOutWidth > 0" class="drag-handle vertical" :class="{ disabled: (layout.editorHeight == 0||layout.editorHeight == 100) }"
             @mousedown="layout.startDrag($event, 'output')">
          <button class="collapse-button" @click="layout.outputLarger()" :style="{ transform: 'translateY(-50%)' }" >
            {{ '▲' }}
          </button>
          <button class="collapse-button" @click="layout.outputSmaller()" :style="{ transform: 'translateY(50%)' }" >
            {{ '▼' }}
          </button>
        </div>

        <div class="view-container" :style="{ height: `${layout.outputHeight}%` }">
          <OutputView />
        </div>
      </div>
      <!-- 图片栏拖动条 -->
      <div class="drag-handle horizontal" :class="{ disabled: (layout.diagramWidth == 0 || layout.ediOutWidth == 0) }"
           @mousedown="layout.startDrag($event, 'diagram')">
        <button v-if="layout.ediOutWidth > 0" class="collapse-button" @click="layout.diagramLarger()" :style="{ transform: 'translateX(-50%)' }">
          {{ '◀' }}
        </button>
        <button class="collapse-button" @click="layout.diagramSmaller()" :style="{ transform: 'translateX(50%)' }">
          {{ '▶' }}
        </button>
      </div>
      <!-- 右侧图表面板 -->
      <div class="view-container" :style="{ width: `${layout.diagramWidth}vw` }">
        <DiagramView />
      </div>
    </div>
  </div>
</template>

<style scoped>
/* 整个页面样式 */
.app-container {
  display: flex;
  flex-direction: column;
  height: 100vh;
}
/* 除去菜单的主体样式 */
.main-container {
  display: flex;
  flex: 1;
  overflow: hidden;
}
/* 代码与输出区域样式 */
.editor-output-container {
  display: flex;
  flex-direction: column;
  flex: 1;
}
/* 每个view框的统一样式 */
.view-container {
  box-shadow: 0 2px 5px rgba(0, 0, 0, 0.2);
  border-radius: 5px;
  overflow: auto;
}
/* 拖动条样式 */
.drag-handle {
  background: #f0f0f0;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  transition: background-color 0.2s;

  /* 左右拖动条 */
  &.horizontal {
    width: 4px;
    &:not(.disabled):hover {
      background: #ddd;
      cursor: col-resize;
    }
  }
  /* 上下拖动条 */
  &.vertical {
    height: 4px;
    &:not(.disabled):hover {
      background: #ddd;
      cursor: row-resize;
    }
  }
}

/* 伸展缩进按钮 */
.collapse-button {
  position: absolute;
  border: none;
  background: #fff;
  border-radius: 4px;
  box-shadow: 0 2px 4px rgba(0,0,0,0.2);
  cursor: pointer;
  font-size: 14px;
  padding: 8px 12px;
  color: #606266;
  transition: all 0.2s ease;
  z-index: 10;
  opacity: 0.2;

  /* 水平拖动条的按钮样式 */
  .horizontal & {
    top: 50%;
    transform: translateY(-50%);
    width: 24px;
    height: 24px;
    display: flex;
    align-items: center;
    justify-content: center;
  }

  /* 垂直拖动条的按钮样式 */
  .vertical & {
    font-size: 18px;
    left: 50%;
    transform: translateX(-50%);
    width: 24px;
    height: 24px;
    display: flex;
    align-items: center;
    justify-content: center;
  }

  &:hover {
    background: #e6e6e6;
    color: #409EFF;
    opacity: 1;
  }

  &:active {
    background: #d9d9d9;
    opacity: 1;
  }
}
</style>