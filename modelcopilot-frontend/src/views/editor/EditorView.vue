<script setup lang="ts">
import { toRaw, computed, onMounted } from 'vue'
import CodeEditorView from '@/views/editor/codeEditor/CodeEditorView.vue'
import { codeEditorSolve } from '@/views/editor/codeEditor/CodeEditorSolve'
import { menuSolve } from '@/views/menu/MenuSolve'
import { fileSolve } from '@/components/file/FileSolve'
import { treeSolve } from '@/views/tree/TreeSolve'
import {type TreeNode} from '@/components/file/FileSolve'

// 调用codeEditor中实现的formatter功能
const codeEditorStore = codeEditorSolve();
const menuStore = menuSolve();
const fileStore = fileSolve();
const treeStore = treeSolve();

// 处理滚轮事件
onMounted(() => {
  const tabsScroll = document.querySelector('.tabs-scroll');
  if (tabsScroll) {
    tabsScroll.addEventListener('wheel', (e: Event) => {
      const wheelEvent = e as WheelEvent;
      if (wheelEvent.deltaY !== 0) {
        e.preventDefault(); // 阻止默认的垂直滚动
        tabsScroll.scrollLeft += wheelEvent.deltaY; // 将垂直滚动转换为水平滚动
      }
    }, { passive: false }); // 添加passive: false以允许preventDefault
  }
});

// 关闭当前文件
const closeFile = async (node: TreeNode) => {
  try {
    //console.log(node)
    //console.log(codeEditorStore.openedFilesNode);
    const realNode = codeEditorStore.openedFilesNode
        .find(n => n.path === node.path); // 关键修改
    //console.log(realNode)
    if (realNode) {
      codeEditorStore.$patch(state => {
        state.openedFilesNode = state.openedFilesNode
            .filter(n => n.path !== realNode.path); // 使用实际引用
      });
    }
    //console.log(codeEditorStore.openedFilesNode);

    if (node.path === codeEditorStore.filePath) {
      codeEditorStore.saveTimer = null;
      await codeEditorStore.disposeEditor(); // 清理方法

      if (codeEditorStore.openedFilesNode.length === 0) {
        codeEditorStore.setFile('', '', null);
        fileStore.setCurrentFile('');
        treeStore.closeCurrentFile();
      } else {
        console.log(codeEditorStore.openedFilesNode);
        treeStore.handleDirectoryClick(codeEditorStore.openedFilesNode[0]);
      }
    }

    //console.log('Editor shutdown successfully');
  } catch (error) {
    console.warn('Graceful shutdown error:', error);
  }
}
</script>

<template>
  <div class="editor-container">
    <!-- 顶部栏 -->
    <div class="top-bar">
      <!-- 文件标签容器 -->
      <div class="tabs-container">
        <div class="tabs-scroll">
          <div
              v-for="node in codeEditorStore.openedFilesNode"
              :key="node.path"
              class="file-tab"
              :class="{ 'active': node.path === codeEditorStore.filePath }"
              @click="treeStore.handleDirectoryClick(node)">
          >
            <span class="file-name">{{ node.name }}</span>
            <button class="close-button" @click.stop="closeFile(node)">×</button>
          </div>
        </div>
      </div>

      <!-- 右侧不同按钮 -->
      <div class="right-controls">
        <button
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
            class="compile-button"
            @click="menuStore.compileModel"
        >
          Compile Model
        </button>
      </div>
    </div>
    <!-- 编辑器内容区域 -->
    <div class="editor-content">
      <CodeEditorView/>
    </div>
  </div>
</template>

<style scoped>
@import "@/components/style/base.css";

.file-tab {
  flex-shrink: 0;
  min-width: 120px;
  position: relative;
  display: flex;
  align-items: center;
  height: 28px;
  background: var(--tab-background);
  border-radius: 4px;
  padding: 0 28px 0 12px;
  transition: all 0.2s ease;
}

.file-tab:hover {
  background: var(--tab-active-background);
}

.file-tab.active {
  background: var(--tab-active-background);
}

.file-name {
  font-size: 13px;
  color: var(--tab-text);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.close-button {
  position: absolute;
  right: 6px;
  top: 50%;
  transform: translateY(-50%);
  width: 18px;
  height: 18px;
  border: none; /* 移除边框 */
  padding: 0; /* 移除内边距 */
  display: flex;
  align-items: center;
  justify-content: center;
  color: var(--tab-close);
  background: transparent; /* 新增透明背景 */
  cursor: pointer;
}

.close-button:hover {
  background: var(--tab-background);
  color: var(--tab-close-hover);
}

.editor-container {
  width: 100%; /* 确保容器宽度随父元素变化 */
  height: 100%;
  display: flex;
  flex-direction: column;
}

.top-bar {
  width: 100%; /* 宽度随容器变化 */
  position: relative;
  height: 32px;
  padding: 0 12px;
  background-color: var(--topbar-background-grey-1);
  display: flex;
  justify-content: space-between;
  z-index: 1000;
  align-items: center;
  gap: 20px;
  overflow: hidden; /* 防止内容溢出 */
}

.tabs-container {
  flex: 1;
  overflow: hidden;
  position: relative;
  margin-right: 6px;
}

.tabs-scroll {
  cursor: pointer;
  display: flex;
  gap: 1px;
  overflow-x: auto;
  scrollbar-width: none; /* Firefox */
  padding: 2px 0; /* 给滚动条留空间 */
  mask-image: linear-gradient(
      to right,
      transparent,
      black 20px,
      black calc(100% - 60px),
      transparent
  ); /* 边缘渐变效果 */
  /* 添加滚轮横向滚动支持 */
  overscroll-behavior-x: contain; /* 防止滚动传播到父元素 */
}

.tabs-scroll::-webkit-scrollbar {
  display: none; /* Chrome/Safari */
}

.right-controls {
  flex-shrink: 0;
  display: flex;
  gap: 8px;
  align-items: center;
  background: var(--topbar-background-grey-1);
  position: sticky;
  right: 0;
  z-index: 1;
  padding-left: 10px; /* 防止标签覆盖 */
  margin-left: auto;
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
  border-radius: 5px;
  background-color: var(--button-background-blue-1);
  color: white;
  cursor: pointer;
  transition: background-color 0.2s ease;
}

.compile-button:hover {
  background-color: var(--button-background-blue-2);
}

.editor-content {
  flex: 1;
  position: relative;
  overflow: hidden;
}

</style>