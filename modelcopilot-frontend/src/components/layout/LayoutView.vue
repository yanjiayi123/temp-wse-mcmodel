<script setup lang="ts">
import MenuView from '@/views/menu/MenuView.vue'
import TreeView from '@/views/tree/TreeView.vue'
import EditorView from '@/views/editor/EditorView.vue'
import OutputView from '@/views/output/OutputView.vue'
import DiagramView from '@/views/diagram/DiagramView.vue'
import { ref, onMounted, onBeforeUnmount } from 'vue'

// 菜单与主区高度固定
const menuHeight = ref(40); // 菜单高度
// 用于处理伸缩的长宽度量(后续直接用比例变量vh/vw，调整高宽时将鼠标移动距离转化为比例)
const treeHeight = ref(window.innerHeight - menuHeight.value); // 树图高度
const treeWidth = ref(window.innerWidth * 0.2) // 树图宽度
const ediOutWeight = ref(window.innerWidth * 0.55) // 代码输出框宽度
const editorHeight = ref(treeHeight.value * 0.7); // 代码框高度
const outputHeight = ref(treeHeight.value * 0.3); // 输出框高度
const diagramWidth = ref(window.innerWidth * 0.25) // 图片框宽度

// 根据浏览器窗口大小更新布局
const updateDimensions = () => {
  treeHeight.value = window.innerHeight - menuHeight.value;
  treeWidth.value = window.innerWidth * 0.2;
  ediOutWeight.value = window.innerWidth * 0.55;
  editorHeight.value = treeHeight.value * 0.7;
  outputHeight.value = treeHeight.value * 0.3;
  diagramWidth.value = window.innerWidth * 0.25;
};

// 监听浏览器窗口大小变化，实时更新布局
onMounted(() => {
  window.addEventListener('resize', updateDimensions);
  updateDimensions(); // 初始化时更新尺寸
});

// 卸载组件时移除监听器
onBeforeUnmount(() => {
  window.removeEventListener('resize', updateDimensions);
});
</script>

<template>
  <div class="app-container">
    <div class="view-container" :style="{ height: menuHeight + 'px' }">
      <MenuView />
    </div>
    <div class="main-container" :style="{ height: treeHeight + 'px' }">
      <div class="view-container" :style="{ width: treeWidth + 'px' }">
        <TreeView />
      </div>
      <div class="editor-output-container" :style="{ width: ediOutWeight + 'px' }">
        <div class="view-container" :style="{ height: editorHeight + 'px' }">
          <EditorView />
        </div>
        <div class="view-container" :style="{ height: outputHeight + 'px' }">
          <OutputView />
        </div>
      </div>
      <div class="view-container" :style="{ width: diagramWidth + 'px' }">
        <DiagramView />
      </div>
    </div>
  </div>
</template>

<style scoped>
/* 整个页面的布局 */
.app-container {
  display: flex;
  flex-direction: column; /* 纵向布局 */
  height: 100vh; /* 填满整个浏览器高度 */
}

/* 除去菜单的主体布局 */
.main-container {
  display: flex;
  flex: 1; /* 根据浏览器大小调整 */
}

/* 代码输出区域的布局 */
.editor-output-container {
  display: flex;
  flex-direction: column; /* 纵向布局 */
  flex: 1; /* 根据浏览器大小调整 */
}

/* 每个view框的统一样式 */
.view-container {
  box-shadow: 0 2px 5px rgba(0, 0, 0, 0.2); /* 添加边界阴影 */
  border-radius: 5px; /* 添加圆角 */
}
</style>